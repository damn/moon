(ns gdl.demo.editor
  (:require [game :refer [create-db
                          get-texture-region
                          safe-get
                          all-raw
                          malli-form
                          save!
                          validate-hum
                          malli-schema
                          create-capabilities
                          create-textures]]
            [clj-commons.pretty.repl :as pretty-repl]
            [gdl.application :as application]
            [gdl.audio :as audio]
            [gdl.config :as config]
            [gdl.file-handle :as file-handle]
            [gdl.files :as files]
            [gdl.graphics :as graphics]
            [gdl.sound :as sound]
            [gdl.state :as state]
            [gdl.color :as color]
            [gdl.colors :as colors]
            [gdl.batch :as batch]
            [gdl.input :as input]
            [gdl.input-buttons :as buttons]
            [gdl.input-keys :as keys]
            [gdl.bitmap-font :as bitmap-font]
            [gdl.bitmap-font.data :as bitmap-font-data]
            [gdl.free-type-font-generator :as free-type-font-generator]
            [gdl.free-type-font-generator.parameter :as font-parameter]
            [gdl.sprite-batch :as sprite-batch]
            [gdl.texture-region :as texture-region]
            [gdl.orthographic-camera :as orthographic-camera]
            [gdl.pixmap :as pixmap]
            [gdl.pixmap-format :as pixmap-format]
            [gdl.texture :as texture]
            [gdl.texture-filter :as texture-filter]
            [gdl.map-layers :as map-layers]
            [gdl.map-properties :as map-properties]
            [gdl.tiled-map :as tiled-map]
            [gdl.tiled-map-tile :as tiled-map-tile]
            [gdl.tiled-map-tile-layer :as tiled-map-tile-layer]
            [gdl.tiled-map-tile-layer-cell :as tiled-map-tile-layer-cell]
            [gdl.static-tiled-map-tile :as static-tiled-map-tile]
            [gdl.tmx-map-loader :as tmx-map-loader]
            [gdl.circle :as circle]
            [gdl.frustum :as frustum]
            [gdl.intersector :as intersector]
            [gdl.rectangle :as rectangle]
            [gdl.vector2 :as vector2]
            [gdl.vector3 :as vector3]
            [gdl.actor :as actor]
            [gdl.event :as event]
            [gdl.group :as group]
            [gdl.stage :as stage]
            [gdl.touchable :as touchable]
            [gdl.button :as button]
            [gdl.button-group :as button-group]
            [gdl.cell :as cell]
            [gdl.check-box :as check-box]
            [gdl.horizontal-group :as horizontal-group]
            [gdl.image :as image]
            [gdl.image-button :as image-button]
            [gdl.label :as label]
            [gdl.scroll-pane :as scroll-pane]
            [gdl.select-box :as select-box]
            [gdl.skin :as skin]
            [gdl.stack :as stack]
            [gdl.table :as table]
            [gdl.text-button :as text-button]
            [gdl.text-field :as text-field]
            [gdl.text-tooltip :as text-tooltip]
            [gdl.tooltip-manager :as tooltip-manager]
            [gdl.widget :as widget]
            [gdl.window :as window]
            [gdl.change-listener :as change-listener]
            [gdl.click-listener :as click-listener]
            [gdl.layout :as layout]
            [gdl.texture-region-drawable :as texture-region-drawable]
            [gdl.align :as align]
            [gdl.disposable :as disposable]
            [gdl.raycaster :as raycaster]
            [gdl.random :as random]
            [gdl.screen-utils :as screen-utils]
            [gdl.shape-drawer :as shape-drawer]
            [gdl.fit-viewport :as fit-viewport]
            [gdl.viewport :as viewport]
            [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.math :as math]
            [clojure.pprint :as pprint]
            [clojure.set :as set]
            [clojure.string :as str]
            [malli.core :as m]
            [malli.error :as me]
            [reduce-fsm :as fsm]))

(defn map-form-k->properties
  "Given a map schema gives a map of key to key properties (like :optional)."
  [map-schema]
  (let [[_m _p & ks] map-schema]
    (into {} (for [[k m? _schema] ks]
               [k (if (map? m?) m?)]))))

(comment
 (= (map-form-k->properties
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]])
    {:foo nil,
     :bar nil,
     :baz {:optional true},
     :boz {:optional false},
     :asdf {:optional true}}))

(defn map-keys [map-schema]
  (let [[_m _p & ks] map-schema]
    (for [[k m? _schema] ks]
      k)))

(comment
 (= (map-keys
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]])
    [:foo :bar :baz :boz :asdf]))

(defn optional? [map-schema k]
  (:optional (k (map-form-k->properties map-schema))))

(comment
 (= (optional?
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]]
     :foo)
    nil)

 (= (optional?
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]]
     :baz)
    true)

 (= (optional?
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]]
     :asdf)
    true))

(defn optional-keyset [map-schema]
  (set (filter #(optional? map-schema %)
               (map-keys map-schema))))

(comment
 (= (optional-keyset
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]])
    #{:baz :asdf}))

(defn property-overview-rows 
  [property-type clicked-id-fn {:keys [editor/all-raw
                                       editor/get-texture-region
                                       editor/property-type->overview-table-props
                                       editor/text-tooltip
                                       editor/new-label]}]
  (let [{:keys [sort-by-fn
                extra-info-text
                columns
                image-scale]} (get property-type->overview-table-props property-type)]
    (for [row (->> (all-raw property-type)
                   (sort-by sort-by-fn)
                   (partition-all columns))]
      (for [property row]
        (let [stack (stack/create)
              texture-region (get-texture-region (or (:entity/image property)
                                                     (first (:animation/frames (:entity/animation property)))))]
          (run! #(group/add-actor! stack %)
                [(doto (image-button/create
                         (doto (texture-region-drawable/create texture-region)
                           (texture-region-drawable/set-min-size! (* image-scale (texture-region/region-width texture-region))
                                                                  (* image-scale (texture-region/region-height texture-region)))))
                   (actor/add-listener! (change-listener/create
                                          (fn [event actor]
                                            (clicked-id-fn actor (:property/id property)))))
                   (actor/add-listener! (text-tooltip (binding [*print-level* 2]
                                                        (with-out-str
                                                          (pprint/pprint property))))))
                 (doto (new-label (extra-info-text property))
                   (actor/set-touchable! touchable/disabled))])
          stack)))))

(defn property-overview-window [property-type clicked-id-fn {:keys [editor/new-window
                                                                    editor/new-text-button] :as editor}]
  (let [window (new-window "Edit")]
    (doseq [row (property-overview-rows property-type clicked-id-fn editor)]
      (doseq [actor row]
        (table/add! window actor))
      (table/row! window))
    (layout/pack! window)
    (table/add! (window/title-table window)
          (doto (new-text-button "X")
            (actor/add-listener! (change-listener/create
                             (fn [_event _actor]
                               (actor/remove! window))))))
    (window/set-modal! window true)
    window))

(defn scaled-image-button [texture-region scale]
  (image-button/create
   (doto (texture-region-drawable/create texture-region)
     (texture-region-drawable/set-min-size! (* scale (texture-region/region-width texture-region))
                                            (* scale (texture-region/region-height texture-region))))))

(defn create-image-widget [image get-texture-region]
  (scaled-image-button (get-texture-region image) 2))

(defn create-animation-widget 
  [{:keys [pad columns]}]
  (let [table (table/create)]
    (cell/pad! (table/defaults table) pad)
    (doseq [actor columns]
      (table/add! table actor))
    (table/row! table)
    (layout/pack! table)
    table))

(defn- boolean-widget-value [widget]
  (check-box/checked? widget))

(defn- create-boolean-widget [checked? skin]
  (doto (check-box/create "" skin)
    (check-box/set-checked! checked?)))

(defn- default-widget-value [widget]
  ((actor/user-object widget) 1))

(defn- truncate ^String [s limit]
  (if (> (count s) limit)
    (str (subs s 0 limit) "...")
    s))

(defn- create-default-widget [v skin]
  (label/create (truncate (binding [*print-level* nil]
                            (pr-str v))
                          60)
                skin))

(defn- enum-widget-value [widget]
  (edn/read-string (select-box/selected widget)))

(defn- create-enum-widget [schema v skin]
  (doto (select-box/create skin)
    (select-box/set-items! (into-array (map pr-str (rest schema))))
    (select-box/set-selected! (pr-str v))))

(defn- number-widget-value [widget]
  (edn/read-string (text-field/text widget)))

(defn- create-number-widget [schema v skin]
  (doto (text-field/create (pr-str v) skin)
    (actor/add-listener! (text-tooltip/create (str schema) skin))))

(defn- string-widget-value [widget]
  (text-field/text widget))

(defn- create-string-widget [schema v skin]
  (doto (text-field/create (str v) skin)
    (actor/add-listener! (text-tooltip/create (str schema) skin))))

(defn- val-max-widget-value [widget]
  (edn/read-string (text-field/text widget)))

(defn- create-val-max-widget [schema v skin]
  (doto (text-field/create (pr-str v) skin)
    (actor/add-listener! (text-tooltip/create (str schema) skin))))

(defn- list-sounds-table [pad rows]
  (let [table (table/create)]
    (cell/pad! (table/defaults table) pad)
    (doseq [columns rows]
      (doseq [actor columns]
        (table/add! table actor))
      (table/row! table))
    (layout/pack! table)
    table))

(defn- create-sound-widget [sound-names sound-name play-sound! skin stage-viewport stage-add-actor!]
  (let [table (table/create)]
    (cell/pad! (table/defaults table) 5)
    (letfn [(play-sound-button [sound-name]
              (doto (text-button/create "play!" skin)
                (actor/add-listener! (change-listener/create
                                 (fn [event _actor]
                                   (play-sound! sound-name))))))
            (choose-sound-button [sound-name]
              (doto (text-button/create sound-name skin)
                (actor/add-listener! (change-listener/create
                                 (fn [event actor]
                                   (group/clear-children! table)
                                   (doseq [cell (sound-columns-fn sound-name)]
                                     (table/add! table (:actor cell)))
                                   (table/row! table)
                                   (actor/remove! (actor/first-ascendant actor window/class))
                                   (layout/pack! (actor/first-ascendant table window/class))
                                   (let [[k _] (actor/user-object table)]
                                     (actor/set-user-object! table [k sound-name])))))))
            (choose-sound-window []
              (let [list-table (list-sounds-table
                                 5
                                 (for [sound-name sound-names]
                                   [(choose-sound-button sound-name)
                                    (play-sound-button sound-name)]))
                    window (window/create "Choose" skin)]
                (doto (table/add! window (scroll-pane/create list-table skin))
                  (cell/width! (+ (actor/width list-table) 50))
                  (cell/height! (min (- (viewport/world-height stage-viewport) 50)
                                (actor/height list-table))))
                (table/row! window)
                (layout/pack! window)
                (table/add! (window/title-table window)
                      (doto (text-button/create "X" skin)
                        (actor/add-listener! (change-listener/create
                                         (fn [_event _actor]
                                           (actor/remove! window))))))
                (window/set-modal! window true)
                window))
            (sound-columns-fn [sound-name]
              [{:actor (doto (text-button/create sound-name skin)
                         (actor/add-listener! (change-listener/create
                                          (fn [_event _actor]
                                            (open-select-fn)))))}
               {:actor (play-sound-button sound-name)}])
            (open-select-fn []
              (stage-add-actor! (choose-sound-window)))]
      (doseq [cell (if sound-name
                     (sound-columns-fn sound-name)
                     [{:actor
                       (doto (text-button/create "No sound" skin)
                         (actor/add-listener! (change-listener/create
                                          (fn [_event _actor]
                                            (open-select-fn)))))}])]
        (table/add! table (:actor cell)))
      (table/row! table)
      table)))

(defn- one-to-one-widget-value [widget]
  (->> (group/children widget)
       (keep actor/user-object)
       first))

(defn- create-one-to-one-widget [[_ property-type] property-id editor]
  (let [table (table/create)]
    (cell/pad! (table/defaults table) 5)
    (letfn [(add-one-to-one-rows [property-id]
              (let [redo-rows (fn [id]
                                (group/clear-children! table)
                                (add-one-to-one-rows id)
                                (layout/pack! (actor/first-ascendant table window/class)))]
                (doseq [row (cond-> []
                              (not property-id) ; can even be nil?
                              (conj [{:actor (doto ((:editor/new-text-button editor) "+")
                                               (actor/add-listener! (change-listener/create
                                                                (fn [event _actor]
                                                                  ((:editor/add-actor! editor)
                                                                   (property-overview-window
                                                                     property-type
                                                                     (fn [actor id]
                                                                       (actor/remove! (actor/first-ascendant actor window/class))
                                                                       (redo-rows id))
                                                                     editor))))))}])
                              property-id
                              ; duplicated property-display-widget for a property ...
                              ; with one-to-many
                              (conj [{:actor (let [property ((:editor/get-property editor) property-id)]
                                               (doto (image/create-from-texture-region ((:editor/get-texture-region editor) 
                                                                            (or (:entity/image property)
                                                                                (first (:animation/frames (:entity/animation property))))))
                                                 (actor/add-listener! ((:editor/text-tooltip editor) 
                                                                 (binding [*print-level* 2]
                                                                   (with-out-str
                                                                     (pprint/pprint property)))))
                                                 (actor/set-user-object! property-id)))}]
                                    [{:actor (doto ((:editor/new-text-button editor) "-")
                                               (actor/add-listener! (change-listener/create
                                                                (fn [event _actor]
                                                                  (redo-rows nil)))))}]))]
                  (doseq [cell row]
                    ; actor not necessary
                    (table/add! table (:actor cell)))
                  (table/row! table))))]
      (add-one-to-one-rows property-id))
    table))

(defn- one-to-many-widget-value [widget]
  (->> (group/children widget)
       (keep actor/user-object)
       set))

(defn- create-one-to-many-widget [[_ property-type] property-ids skin editor]
  (let [table (table/create)]
    (cell/pad! (table/defaults table) 5)
    (letfn [(add-one-to-many-rows [property-ids]
              (let [redo-rows (fn [property-ids]
                                (group/clear-children! table)
                                (add-one-to-many-rows property-ids)
                                ; editor window callback instead ? 
                                (layout/pack! (actor/first-ascendant table window/class))
                                )]
                (doseq [row
                        [[{:actor (doto (text-button/create "+" skin)
                                    (actor/add-listener! (change-listener/create
                                                     (fn [event _actor]
                                                       ((:editor/add-actor! editor)
                                                        (property-overview-window
                                                          property-type
                                                          (fn [actor id]
                                                            (actor/remove! (actor/first-ascendant actor window/class))
                                                            (redo-rows (conj property-ids id)))
                                                          editor))))))}]
                         (for [property-id property-ids]
                           (let [property ((:editor/get-property editor) property-id)]
                             {:actor (doto (image/create-from-texture-region ((:editor/get-texture-region editor) 
                                                                  (or (:entity/image property)
                                                                      (first (:animation/frames (:entity/animation property))))))
                                       (actor/add-listener! (text-tooltip/create (binding [*print-level* 2]
                                                                      (with-out-str
                                                                        (pprint/pprint property)))
                                                                    skin))
                                       (actor/set-user-object! property-id))}))
                         (for [id property-ids]
                           {:actor (doto (text-button/create "-" skin)
                                     (actor/add-listener! (change-listener/create
                                                      (fn [event _actor]
                                                        (redo-rows (disj property-ids id))))))})]]
                  (doseq [cell row]
                    (table/add! table (:actor cell)))
                  (table/row! table))))]
      (add-one-to-many-rows property-ids))
    table))

(defn- k-label-text [k]
  (name k))

(defn- add-horiz-sep! [table colspan]
  (doto (table/add! table nil)
    (cell/pad-top! 2)
    (cell/pad-bottom! 2)
    (cell/colspan! colspan)
    (cell/fill-x!)
    (cell/expand-x!))
  (table/row! table))

(defn- add-component-window 
  [skin columns]
  (let [window (window/create "Choose" skin)]
    (cell/pad! (table/defaults window) 5)
    (table/add! (window/title-table window)
          (doto (text-button/create "X" skin)
            (actor/add-listener! (change-listener/create
                             (fn [_event _actor]
                               (actor/remove! window))))))
    (window/set-modal! window true)
    (doseq [{:keys [text f]} columns]
      (table/add! window (doto (text-button/create text skin)
                     (actor/add-listener! (change-listener/create
                                      (fn [event _actor]
                                        (actor/remove! window)
                                        (f))))))
      (table/row! window))
    (layout/pack! window)
    window))

(defn- map-widget-table-create
  [{:keys [map-schema-keys
           rebuild-editor-window!
           schema
           k->widget
           k->optional?
           ks-sorted
           opt?
           widget-value
           skin
           editor
           new-default-value-widget
           map-schema-keys
           ]}]
  (let [table (doto (table/create)
                (actor/set-name! "moon.db.schema.map.ui.widget"))
        component-row-table (fn
                              [{:keys [display-remove-component-button?
                                       k]}]
                              (let [row-table (table/create)]
                                (cell/pad! (table/defaults table) 2)
                                (doto (table/add! row-table (when display-remove-component-button?
                                                        (doto (text-button/create "-" skin)
                                                          (actor/add-listener! (change-listener/create
                                                                           (fn [event _actor]
                                                                             (actor/remove! (first (filter (fn [actor]
                                                                                                       (and (actor/user-object actor)
                                                                                                            (= k ((actor/user-object actor) 0))))
                                                                                                     (group/children table))))
                                                                             (rebuild-editor-window!)))))
                                                        (label/create "." skin)))
                                  (cell/left!))
                                (table/add! row-table (label/create (k-label-text k) skin))
                                (table/row! row-table)
                                (layout/pack! row-table)
                                row-table))
        add-component-row! (fn [opts]
                             (doto (table/add! table (component-row-table opts))
                               (cell/right!))
                             (doto (table/add! table nil)
                               (cell/pad-top! 2)
                               (cell/pad-bottom! 2)
                               (cell/fill-y!)
                               (cell/expand-y!))
                             (doto (table/add! table (:editor-widget opts))
                               (cell/left!))
                             (table/row! table))
        open-add-component-window! (fn []
                                     ((:editor/add-actor! editor)
                                      (let [columns (sort (remove (set (keys (widget-value schema table)))
                                                                  map-schema-keys))
                                            columns (for [k columns]
                                                      {:text (name k)
                                                       :f (fn []
                                                            (add-component-row!
                                                              {:editor-widget (new-default-value-widget k)
                                                               :k k
                                                               :display-remove-component-button? (k->optional? k)})
                                                            (rebuild-editor-window!))})]
                                        (add-component-window skin columns))))
        colspan 3]
    (cell/pad! (table/defaults table) 5)
    (when opt?
      (doto (table/add! table (doto (text-button/create "Add component" skin)
                          (actor/add-listener! (change-listener/create
                                           (fn [_event _actor]
                                             (open-add-component-window!))))))
        (cell/colspan! colspan))
      (table/row! table)
      (add-horiz-sep! table colspan))
    (doseq [[i k] (map-indexed vector ks-sorted)]
      (when (pos? i)
        (add-horiz-sep! table colspan))
      (add-component-row! {:editor-widget (k->widget k)
                           :k k
                           :display-remove-component-button? (k->optional? k)}))
    table))

(defn- property-editor-table [widget on-save on-delete skin]
  (let [table (table/create)]
    (cell/pad! (table/defaults table) 5)
    (doto (table/add! table widget)
      (cell/colspan! 2))
    (table/row! table)
    (doto (table/add! table (doto (text-button/create "Save [LIGHT_GRAY](ENTER)[]" skin)
                        (actor/add-listener! (change-listener/create
                                         (fn [event actor]
                                           (on-save actor))))))
      (cell/center!))
    (doto (table/add! table (doto (text-button/create "Delete" skin)
                        (actor/add-listener! (change-listener/create
                                         (fn [event actor]
                                           (on-delete actor))))))
      (cell/center!))
    (table/row! table)
    (layout/pack! table)
    table))

(defn editor-application-listener 
  [editor-config]
  (let [properties-file (io/resource "properties.edn")
        schemas (-> "schema.edn" io/resource slurp edn/read-string)
        db (atom (create-db schemas (-> properties-file slurp edn/read-string)))
        editor-stage (atom nil)
        property-type->overview-table-props {:properties/audiovisuals {:columns 10
                                                                       :image-scale 2
                                                                       :sort-by-fn (comp name :property/id)
                                                                       :extra-info-text (constantly "")}
                                             :properties/creatures    {:columns 15
                                                                       :image-scale 1.5
                                                                       :sort-by-fn #(vector (:creature/level %)
                                                                                            (name (:entity/species %))
                                                                                            (name (:property/id %)))
                                                                       :extra-info-text #(str (:creature/level %))}
                                             :properties/items        {:columns 20
                                                                       :image-scale 1.1
                                                                       :sort-by-fn #(vector (name (:item/slot %))
                                                                                            (name (:property/id %)))
                                                                       :extra-info-text (constantly "")}
                                             :properties/projectiles  {:columns 16
                                                                       :image-scale 2
                                                                       :sort-by-fn (comp name :property/id)
                                                                       :extra-info-text (constantly "")}
                                             :properties/skills       {:columns 16
                                                                       :image-scale 2
                                                                       :sort-by-fn (comp name :property/id)
                                                                       :extra-info-text (constantly "")}}
        textures (atom nil)
        image->texture-region #(get-texture-region @textures %)
        skin (atom nil)
        sounds (atom nil)
        editor {:editor/all-raw
                (fn [property-type]
                  (all-raw @db property-type))
                :editor/get-property
                (fn [property-id]
                  (safe-get @db property-id))
                :editor/get-texture-region
                image->texture-region
                :editor/property-type->overview-table-props
                property-type->overview-table-props
                :editor/text-tooltip
                (fn [text]
                  (text-tooltip/create text @skin))
                :editor/new-label
                (fn [text]
                  (label/create text @skin))
                :editor/new-window
                (fn [title]
                  (window/create title @skin))
                :editor/new-text-button
                (fn [title]
                  (text-button/create title @skin))
                :editor/get-viewport
                #(stage/viewport @editor-stage)
                :editor/add-actor!
                #(stage/add-actor! @editor-stage %)
                :editor/sound-names
                (fn [] (keys @sounds))
                :editor/play-sound!
                (fn [sound-name] 
                  (sound/play! (safe-get @sounds sound-name)))
                }
        property-k-order-index (zipmap [:property/id
                                        :property/pretty-name
                                        :entity/image
                                        :entity/animation
                                        :entity/species
                                        :creature/level
                                        :entity/width
                                        :entity/height
                                        :entity/flying?
                                        :item/slot
                                        :projectile/speed
                                        :projectile/max-range
                                        :projectile/piercing?
                                        :skill/action-time-modifier-key
                                        :skill/action-time
                                        :skill/start-action-sound
                                        :skill/cost]
                                       (range))
        property-types [:properties/audiovisuals
                        :properties/creatures 
                        :properties/items
                        :properties/projectiles
                        :properties/skills]
        property-editor-window (fn property-editor-window [property]
                                 (let [schema (get schemas (keyword "properties" (namespace (:property/id property))))
                                       widget-value (fn widget-value [[schema-k] widget]
                                                      (case schema-k
                                                        :s/animation (default-widget-value widget)
                                                        :s/boolean (boolean-widget-value widget)
                                                        :s/enum (enum-widget-value widget)
                                                        :s/image (default-widget-value widget)
                                                        :s/map (into {}
                                                                     (for [widget (filter (comp vector? actor/user-object) (group/children widget))
                                                                           :let [[k _] (actor/user-object widget)]]
                                                                       [k (widget-value (get schemas k) widget)]))
                                                        :s/number (number-widget-value widget)
                                                        :s/one-to-many (one-to-many-widget-value widget)
                                                        :s/one-to-one (one-to-one-widget-value widget)
                                                        :s/qualified-keyword (default-widget-value widget) 
                                                        :s/some (default-widget-value widget)
                                                        :s/sound (default-widget-value widget)
                                                        :s/string (string-widget-value widget)
                                                        :s/val-max (val-max-widget-value widget)))
                                       rebuild-editor-window! (fn []
                                                                (let [window (-> (stage/root @editor-stage)
                                                                                 (group/find-actor "moon.ui.clojure.editor-window"))
                                                                      map-widget-table (group/find-actor window "moon.db.schema.map.ui.widget")
                                                                      property (widget-value schema map-widget-table)]
                                                                  (actor/remove! window)
                                                                  (stage/add-actor! @editor-stage (property-editor-window property))))
                                       create-map-widget (fn [schema m build-widget]
                                                           (map-widget-table-create
                                                             {:map-schema-keys (map-keys (malli-form schemas schema))
                                                              :rebuild-editor-window! rebuild-editor-window!
                                                              :schema schema
                                                              :widget-value widget-value
                                                              :skin @skin
                                                              :editor editor
                                                              :new-default-value-widget (fn [k]
                                                                                          (build-widget (get schemas k)
                                                                                                        k
                                                                                                        (let [schema (get schemas k)]
                                                                                                          (cond
                                                                                                            (#{:s/map} (schema 0)) {}
                                                                                                            :else nil))))
                                                              :k->widget (into {}
                                                                               (for [[k v] m]
                                                                                 [k (build-widget (get schemas k) k v)]))
                                                              :k->optional? #(optional? (malli-form schemas schema) %)
                                                              :ks-sorted (map key (sort-by (fn [[k _]] (get property-k-order-index k Integer/MAX_VALUE)) m))
                                                              :opt? (seq (set/difference (optional-keyset (malli-form schemas schema))
                                                                                         (set (keys m))))}))
                                       create-widget (fn create-widget [[schema-k :as schema] v]
                                                       (case schema-k
                                                         :s/animation (create-animation-widget 
                                                                        {:columns (for [image (:animation/frames v)]
                                                                                    (scaled-image-button (image->texture-region image) 2))
                                                                         :pad 1})
                                                         :s/boolean (create-boolean-widget v @skin)
                                                         :s/enum (create-enum-widget schema v @skin)
                                                         :s/image (create-image-widget v image->texture-region)
                                                         :s/map (create-map-widget schema v
                                                                                   (fn build-widget [schema k v] 
                                                                                     (let [widget (create-widget schema v)]
                                                                                       (actor/set-user-object! widget [k v])
                                                                                       widget)))
                                                         :s/number (create-number-widget schema v @skin)
                                                         :s/one-to-many (create-one-to-many-widget schema v @skin editor)
                                                         :s/one-to-one (create-one-to-one-widget schema v editor)
                                                         :s/qualified-keyword (create-default-widget v @skin)
                                                         :s/some (create-default-widget v @skin)
                                                         :s/sound (create-sound-widget ((:editor/sound-names editor))
                                                                                       v 
                                                                                       (:editor/play-sound! editor)
                                                                                       @skin
                                                                                       ((:editor/get-viewport editor))
                                                                                       (:editor/add-actor! editor))
                                                         :s/string (create-string-widget schema v @skin)
                                                         :s/val-max (create-val-max-widget schema v @skin)))
                                       widget (create-widget schema property)
                                       scroll-pane-height (viewport/world-height (stage/viewport @editor-stage))
                                       property-id (:property/id property)
                                       with-window-close (fn [f]
                                                           (fn [actor]
                                                             (try
                                                               (swap! db f)
                                                               (actor/remove! (actor/first-ascendant actor window/class))
                                                               (catch Throwable t
                                                                 (binding [*print-level* 3]
                                                                   (pretty-repl/pretty-pst t 24))))))
                                       on-delete (with-window-close 
                                                   (fn [db]
                                                     (assert (contains? db property-id))
                                                     (let [new-db (dissoc db property-id)]
                                                       (save! new-db properties-file)
                                                       new-db)))
                                       on-save (with-window-close 
                                                 (fn [db]
                                                   (let [property (widget-value schema widget)
                                                         id (:property/id property)]
                                                     (assert (contains? property :property/id))
                                                     (assert (contains? db id))
                                                     (let [k (keyword "properties" (namespace (:property/id property)))]
                                                       (validate-hum (malli-schema schemas k) property))
                                                     (let [new-db (assoc db id property)]
                                                       (save! new-db properties-file)
                                                       new-db))))
                                       table (property-editor-table widget on-save on-delete @skin)
                                       window (window/create "[SKY]Property[]" @skin)]
                                   (cell/pad! (table/defaults window) 5)
                                   (let [c (table/add! window (scroll-pane/create table @skin))]
                                     (cell/width! c (+ (actor/width table) 50))
                                     (cell/height! c (min (- scroll-pane-height 50)
                                                     (actor/height table))))
                                   (table/row! window)
                                   (layout/pack! window)
                                   (table/add! (window/title-table window)
                                         (doto (text-button/create "X" @skin)
                                           (actor/add-listener! (change-listener/create
                                                            (fn [_event _actor]
                                                              (actor/remove! window))))))
                                   (window/set-modal! window true)
                                   (group/add-actor! window (actor/create
                                                              {:act!
                                                               (fn [this _delta]
                                                                 (when (input/key-just-pressed? (state/input) keys/enter)
                                                                   (on-save this)))
                                                               :draw!
                                                               (fn [_this _batch _parent-alpha])}))
                                   (actor/set-name! window "moon.ui.clojure.editor-window")
                                   window))
        main-window (fn []
                      (let [window (window/create "Edit" @skin)]
                        (doseq [property-type property-types]
                          (table/add! window (doto (text-button/create (str/capitalize (name property-type)) @skin)
                                         (actor/add-listener! (change-listener/create
                                                          (fn [_event _actor]
                                                            (stage/add-actor! @editor-stage
                                                                        (property-overview-window
                                                                          property-type
                                                                          (fn [_actor id]
                                                                            (stage/add-actor! @editor-stage
                                                                                        (property-editor-window ((:editor/get-property editor) id))))
                                                                          editor)))))))
                          (table/row! window))
                        (layout/pack! window)
                        window))
        state (atom nil)]
    {:create!
     (fn []
       (let [{:keys [new-sound 
                     internal 
                     set-input-processor!
                     clear-screen!]} (create-capabilities)
             batch (sprite-batch/create)]
         (reset! skin (skin/create (internal (:skin editor-config))))
         (bitmap-font-data/set-markup-enabled! (bitmap-font/data (skin/font @skin "default-font")) true)
         (reset! editor-stage (stage/create (fit-viewport/create 1440 900) batch))
         (reset! sounds (into {}
                              (for [path (-> (:sounds editor-config) io/resource slurp edn/read-string)]
                                [path (new-sound (internal path))])))
         (reset! textures (create-textures internal (:textures editor-config)))
         (set-input-processor! @editor-stage)
         (stage/add-actor! @editor-stage (main-window))
         (reset! state {
                        :dispose! (fn []
                                    (run! disposable/dispose! (vals @sounds))
                                    (disposable/dispose! batch)
                                    (disposable/dispose! @skin)
                                    (run! disposable/dispose! (vals @textures)))
                        :render! (fn []
                                   (clear-screen! 0 0 0 0)
                                   (stage/act! @editor-stage)
                                   (stage/draw! @editor-stage))
                        :resize! (fn [width height]
                                   (viewport/update! (stage/viewport @editor-stage) width height true))
                        })))
     :dispose! (fn [] ((:dispose! @state)))
     :render! (fn [] ((:render! @state)))
     :resize!  (fn [width height] ((:resize! @state) width height))
     :pause! (fn [])
     :resume! (fn [])
     }))

(defn -main []
  (config/use-glfw-async!)
  (application/create (editor-application-listener
                         {
                          :skin "skin/uiskin.json"
                          :sounds "sounds.edn"
                          :textures {:folder "resources/"
                                     :extensions #{"png" "bmp"}}
                          })
                       {:title "Editor"
                        :width 1440 
                        :height 900 
                        :fps 60}))
