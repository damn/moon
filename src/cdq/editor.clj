(ns cdq.editor
  (:import (com.badlogic.gdx ApplicationListener Audio Files Gdx Input Input$Keys)
           (com.badlogic.gdx.audio Sound)
           (com.badlogic.gdx.files FileHandle)
           (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application Lwjgl3ApplicationConfiguration)
           (com.badlogic.gdx.graphics OrthographicCamera)
           (com.badlogic.gdx.graphics.g2d BitmapFont BitmapFont$BitmapFontData SpriteBatch TextureRegion)
           (com.badlogic.gdx.scenes.scene2d Actor Group Stage Touchable)
           (com.badlogic.gdx.scenes.scene2d.ui CheckBox Image ImageButton Label ScrollPane SelectBox Skin Stack Table Cell TextButton TextField TextTooltip Window)
           (com.badlogic.gdx.scenes.scene2d.utils ChangeListener Drawable Layout TextureRegionDrawable)
           (com.badlogic.gdx.utils.viewport ScalingViewport Viewport)
           (com.badlogic.gdx.utils Disposable ScreenUtils Scaling))
  (:require [clj-commons.pretty.repl :as pretty-repl]
            [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.pprint :as pprint]
            [clojure.set :as set]
            [clojure.string :as str]
            [com.github.damn.gdl :refer [all-raw
                                         create-db
                                         create-textures
                                         get-texture-region
                                         malli-form
                                         malli-schema
                                         safe-get
                                         validate-hum]]))

(defn- recur-sort [m]
  (into (sorted-map)
        (zipmap (keys m)
                (map #(if (map? %)
                        (recur-sort %)
                        %)
                     (vals m)))))

(defn save! [db file]
  (let [data (->> (vals db)
                  (sort-by #(keyword "properties" (namespace (:property/id %))))
                  (map recur-sort)
                  doall)]
    (.start
     (Thread.
      (fn []
        (binding [*print-level* nil]
          (->> data
               pprint/pprint
               with-out-str
               (spit file))))))))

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
        (let [stack (Stack.)
              texture-region (get-texture-region (or (:entity/image property)
                                                     (first (:animation/frames (:entity/animation property)))))]
          (run! #(Group/.addActor stack %)
                [(doto (ImageButton. ^Drawable
                         (doto (TextureRegionDrawable. ^TextureRegion texture-region)
                           (.setMinSize (* image-scale (TextureRegion/.getRegionWidth texture-region)) (* image-scale (TextureRegion/.getRegionHeight texture-region)))))
                   (Actor/.addListener (proxy [ChangeListener] []
  (changed [event actor]
    (clicked-id-fn actor (:property/id property)))))
                   (Actor/.addListener (text-tooltip (binding [*print-level* 2]
                                                        (with-out-str
                                                          (pprint/pprint property))))))
                 (doto (new-label (extra-info-text property))
                   (Actor/.setTouchable Touchable/disabled))])
          stack)))))

(defn property-overview-window [property-type clicked-id-fn {:keys [editor/new-window
                                                                    editor/new-text-button] :as editor}]
  (let [window (new-window "Edit")]
    (doseq [row (property-overview-rows property-type clicked-id-fn editor)]
      (doseq [actor row]
        (Table/.add window ^Actor actor))
      (Table/.row window))
    (Layout/.pack window)
    (Table/.add (.getTitleTable ^Window window) ^Actor (doto (new-text-button "X")
            (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (Actor/.remove window))))))
    (.setModal ^Window window true)
    window))

(defn scaled-image-button [texture-region scale]
  (ImageButton. ^Drawable
   (doto (TextureRegionDrawable. ^TextureRegion texture-region)
     (.setMinSize (* scale (TextureRegion/.getRegionWidth texture-region)) (* scale (TextureRegion/.getRegionHeight texture-region))))))

(defn create-image-widget [image get-texture-region]
  (scaled-image-button (get-texture-region image) 2))

(defn create-animation-widget 
  [{:keys [pad columns]}]
  (let [table (Table.)]
    (Cell/.pad (Table/.defaults table) (float pad))
    (doseq [actor columns]
      (Table/.add table ^Actor actor))
    (Table/.row table)
    (Layout/.pack table)
    table))

(defn checked? [^CheckBox check-box]
  (.isChecked check-box))

(defn- boolean-widget-value [widget]
  (checked? widget))

(defn- create-boolean-widget [checked? skin]
  (doto (CheckBox. "" ^Skin skin)
    (.setChecked checked?)))

(defn- default-widget-value [widget]
  ((Actor/.getUserObject widget) 1))

(defn- truncate ^String [s limit]
  (if (> (count s) limit)
    (str (subs s 0 limit) "...")
    s))

(defn- create-default-widget [v skin]
  (Label. ^String (truncate (binding [*print-level* nil]
                            (pr-str v))
                          60) ^Skin skin))

(defn get-selected [^SelectBox select-box]
  (.getSelected select-box))

(defn- enum-widget-value [widget]
  (edn/read-string (get-selected widget)))

(defn- create-enum-widget [schema v skin]
  (doto (SelectBox. ^Skin skin)
    (.setItems ^"[Ljava.lang.Object;" (into-array (map pr-str (rest schema))))
    (.setSelected (pr-str v))))

(defn get-text
  [^TextField text-field]
  (.getText text-field))

(defn- number-widget-value [widget]
  (edn/read-string (get-text widget)))

(defn ->TextField [^String text skin]
  (TextField. text ^Skin skin))

(defn- create-number-widget [schema v skin]
  (doto (->TextField (pr-str v) skin)
    (Actor/.addListener (TextTooltip. ^String (str schema) ^Skin skin))))

(defn- string-widget-value [widget]
  (get-text widget))

(defn- create-string-widget [schema v skin]
  (doto (->TextField (str v) skin)
    (Actor/.addListener (TextTooltip. ^String (str schema) ^Skin skin))))

(defn- val-max-widget-value [widget]
  (edn/read-string (get-text widget)))

(defn- create-val-max-widget [schema v skin]
  (doto (->TextField (pr-str v) skin)
    (Actor/.addListener (TextTooltip. ^String (str schema) ^Skin skin))))

(defn- list-sounds-table [pad rows]
  (let [table (Table.)]
    (Cell/.pad (Table/.defaults table) (float pad))
    (doseq [columns rows]
      (doseq [actor columns]
        (Table/.add table ^Actor actor))
      (Table/.row table))
    (Layout/.pack table)
    table))

(defn- create-sound-widget [sound-names sound-name play-sound! skin stage-viewport stage-add-actor!]
  (let [table (Table.)]
    (Cell/.pad (Table/.defaults table) (float 5))
    (letfn [(play-sound-button [sound-name]
              (doto (TextButton. "play!" ^Skin skin)
                (Actor/.addListener (proxy [ChangeListener] []
  (changed [event _actor]
    (play-sound! sound-name))))))
            (choose-sound-button [sound-name]
              (doto (TextButton. ^String sound-name ^Skin skin)
                (Actor/.addListener (proxy [ChangeListener] []
  (changed [event actor]
    (Group/.clearChildren table)
                                   (doseq [cell (sound-columns-fn sound-name)]
                                     (Table/.add table ^Actor (:actor cell)))
                                   (Table/.row table)
                                   (Actor/.remove (Actor/.firstAscendant actor Window))
                                   (Layout/.pack (Actor/.firstAscendant table Window))
                                   (let [[k _] (Actor/.getUserObject table)]
                                     (Actor/.setUserObject table [k sound-name])))))))
            (choose-sound-window []
              (let [list-table (list-sounds-table
                                 5
                                 (for [sound-name sound-names]
                                   [(choose-sound-button sound-name)
                                    (play-sound-button sound-name)]))
                    window (Window. "Choose" ^Skin skin)]
                (doto (Table/.add window ^Actor (ScrollPane. ^Actor list-table ^Skin skin))
                  (Cell/.width (float (+ (Actor/.getWidth list-table) 50)))
                  (Cell/.height (float (min (- (Viewport/.getWorldHeight stage-viewport) 50)
                                (Actor/.getHeight list-table)))))
                (Table/.row window)
                (Layout/.pack window)
                (Table/.add (.getTitleTable ^Window window) ^Actor (doto (TextButton. "X" ^Skin skin)
                        (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (Actor/.remove window))))))
                (.setModal window true)
                window))
            (sound-columns-fn [sound-name]
              [{:actor (doto (TextButton. ^String sound-name ^Skin skin)
                         (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (open-select-fn)))))}
               {:actor (play-sound-button sound-name)}])
            (open-select-fn []
              (stage-add-actor! (choose-sound-window)))]
      (doseq [cell (if sound-name
                     (sound-columns-fn sound-name)
                     [{:actor
                       (doto (TextButton. "No sound" ^Skin skin)
                         (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (open-select-fn)))))}])]
        (Table/.add table ^Actor (:actor cell)))
      (Table/.row table)
      table)))

(defn- one-to-one-widget-value [widget]
  (->> (Group/.getChildren widget)
       (keep #(Actor/.getUserObject %))
       first))

(defn- create-one-to-one-widget [[_ property-type] property-id editor]
  (let [table (Table.)]
    (Cell/.pad (Table/.defaults table) (float 5))
    (letfn [(add-one-to-one-rows [property-id]
              (let [redo-rows (fn [id]
                                (Group/.clearChildren table)
                                (add-one-to-one-rows id)
                                (Layout/.pack (Actor/.firstAscendant table Window)))]
                (doseq [row (cond-> []
                              (not property-id) ; can even be nil?
                              (conj [{:actor (doto ((:editor/new-text-button editor) "+")
                                               (Actor/.addListener (proxy [ChangeListener] []
  (changed [event _actor]
    ((:editor/add-actor! editor)
                                                                   (property-overview-window
                                                                     property-type
                                                                     (fn [actor id]
                                                                       (Actor/.remove (Actor/.firstAscendant actor Window))
                                                                       (redo-rows id))
                                                                     editor))))))}])
                              property-id
                              ; duplicated property-display-widget for a property ...
                              ; with one-to-many
                              (conj [{:actor (let [property ((:editor/get-property editor) property-id)]
                                               (doto (Image. ^TextureRegion ((:editor/get-texture-region editor) 
                                                                            (or (:entity/image property)
                                                                                (first (:animation/frames (:entity/animation property))))))
                                                 (Actor/.addListener ((:editor/text-tooltip editor) 
                                                                 (binding [*print-level* 2]
                                                                   (with-out-str
                                                                     (pprint/pprint property)))))
                                                 (Actor/.setUserObject property-id)))}]
                                    [{:actor (doto ((:editor/new-text-button editor) "-")
                                               (Actor/.addListener (proxy [ChangeListener] []
  (changed [event _actor]
    (redo-rows nil)))))}]))]
                  (doseq [cell row]
                    ; actor not necessary
                    (Table/.add table ^Actor (:actor cell)))
                  (Table/.row table))))]
      (add-one-to-one-rows property-id))
    table))

(defn- one-to-many-widget-value [widget]
  (->> (Group/.getChildren widget)
       (keep #(Actor/.getUserObject %))
       set))

(defn- create-one-to-many-widget [[_ property-type] property-ids skin editor]
  (let [table (Table.)]
    (Cell/.pad (Table/.defaults table) (float 5))
    (letfn [(add-one-to-many-rows [property-ids]
              (let [redo-rows (fn [property-ids]
                                (Group/.clearChildren table)
                                (add-one-to-many-rows property-ids)
                                ; editor window callback instead ? 
                                (Layout/.pack (Actor/.firstAscendant table Window))
                                )]
                (doseq [row
                        [[{:actor (doto (TextButton. "+" ^Skin skin)
                                    (Actor/.addListener (proxy [ChangeListener] []
  (changed [event _actor]
    ((:editor/add-actor! editor)
                                                        (property-overview-window
                                                          property-type
                                                          (fn [actor id]
                                                            (Actor/.remove (Actor/.firstAscendant actor Window))
                                                            (redo-rows (conj property-ids id)))
                                                          editor))))))}]
                         (for [property-id property-ids]
                           (let [property ((:editor/get-property editor) property-id)]
                             {:actor (doto (Image. ^TextureRegion ((:editor/get-texture-region editor) 
                                                                  (or (:entity/image property)
                                                                      (first (:animation/frames (:entity/animation property))))))
                                      (Actor/.addListener (TextTooltip. ^String (str (binding [*print-level* 2]
                                                                                             (with-out-str
                                                                                               (pprint/pprint property)))) ^Skin skin))
                                       (Actor/.setUserObject property-id))}))
                         (for [id property-ids]
                           {:actor (doto (TextButton. "-" ^Skin skin)
                                     (Actor/.addListener (proxy [ChangeListener] []
  (changed [event _actor]
    (redo-rows (disj property-ids id))))))})]]
                  (doseq [cell row]
                    (Table/.add table ^Actor (:actor cell)))
                  (Table/.row table))))]
      (add-one-to-many-rows property-ids))
    table))

(defn- k-label-text [k]
  (name k))

(defn- add-horiz-sep! [table colspan]
  (doto (Table/.add table (cast Actor nil))
    (Cell/.padTop (float 2))
    (Cell/.padBottom (float 2))
    (Cell/.colspan (int colspan))
    (Cell/.fillX)
    (Cell/.expandX))
  (Table/.row table))

(defn- add-component-window 
  [skin columns]
  (let [window (Window. "Choose" ^Skin skin)]
    (Cell/.pad (Table/.defaults window) (float 5))
    (Table/.add (.getTitleTable ^Window window) ^Actor (doto (TextButton. "X" ^Skin skin)
            (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (Actor/.remove window))))))
    (.setModal window true)
    (doseq [{:keys [text f]} columns]
      (Table/.add window ^Actor (doto (TextButton. ^String text ^Skin skin)
                     (Actor/.addListener (proxy [ChangeListener] []
  (changed [event _actor]
    (Actor/.remove window)
                                        (f))))))
      (Table/.row window))
    (Layout/.pack window)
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
  (let [table (doto (Table.)
                (Actor/.setName "moon.db.schema.map.ui.widget"))
        component-row-table (fn
                              [{:keys [display-remove-component-button?
                                       k]}]
                              (let [row-table (Table.)]
                                (Cell/.pad (Table/.defaults table) (float 2))
                                (doto (Table/.add row-table ^Actor (when display-remove-component-button?
                                                        (doto (TextButton. "-" ^Skin skin)
                                                          (Actor/.addListener (proxy [ChangeListener] []
  (changed [event _actor]
    (Actor/.remove (first (filter (fn [actor]
                                                                                                       (and (Actor/.getUserObject actor)
                                                                                                            (= k ((Actor/.getUserObject actor) 0))))
                                                                                                     (Group/.getChildren table))))
                                                                             (rebuild-editor-window!)))))
                                                        (Label. "." ^Skin skin)))
                                  (Cell/.left))
                                (Table/.add row-table ^Actor (Label. ^String (k-label-text k) ^Skin skin))
                                (Table/.row row-table)
                                (Layout/.pack row-table)
                                row-table))
        add-component-row! (fn [opts]
                             (doto (Table/.add table ^Actor (component-row-table opts))
                               (Cell/.right))
                             (doto (Table/.add table (cast Actor nil))
                               (Cell/.padTop (float 2))
                               (Cell/.padBottom (float 2))
                               (Cell/.fillY)
                               (Cell/.expandY))
                             (doto (Table/.add table ^Actor (:editor-widget opts))
                               (Cell/.left))
                             (Table/.row table))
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
    (Cell/.pad (Table/.defaults table) (float 5))
    (when opt?
      (doto (Table/.add table ^Actor (doto (TextButton. "Add component" ^Skin skin)
                          (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (open-add-component-window!))))))
        (Cell/.colspan (int colspan)))
      (Table/.row table)
      (add-horiz-sep! table colspan))
    (doseq [[i k] (map-indexed vector ks-sorted)]
      (when (pos? i)
        (add-horiz-sep! table colspan))
      (add-component-row! {:editor-widget (k->widget k)
                           :k k
                           :display-remove-component-button? (k->optional? k)}))
    table))

(defn- property-editor-table [widget on-save on-delete skin]
  (let [table (Table.)]
    (Cell/.pad (Table/.defaults table) (float 5))
    (doto (Table/.add table ^Actor widget)
      (Cell/.colspan (int 2)))
    (Table/.row table)
    (doto (Table/.add table ^Actor (doto (TextButton. "Save [LIGHT_GRAY](ENTER)[]" ^Skin skin)
                        (Actor/.addListener (proxy [ChangeListener] []
  (changed [event actor]
    (on-save actor))))))
      (Cell/.center))
    (doto (Table/.add table ^Actor (doto (TextButton. "Delete" ^Skin skin)
                        (Actor/.addListener (proxy [ChangeListener] []
  (changed [event actor]
    (on-delete actor))))))
      (Cell/.center))
    (Table/.row table)
    (Layout/.pack table)
    table))

(defn editor-application 
  []
  (let [editor-config {
                       :skin "skin/uiskin.json"
                       :sounds "sounds.edn"
                       :textures {:folder "resources/"
                                  :extensions #{"png" "bmp"}}
                       }
        properties-file (io/resource "properties.edn")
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
                  (TextTooltip. ^String text ^Skin @skin))
                :editor/new-label
                (fn [text]
                  (Label. ^String text ^Skin @skin))
                :editor/new-window
                (fn [title]
                  (Window. ^String title ^Skin @skin))
                :editor/new-text-button
                (fn [title]
                  (TextButton. ^String title ^Skin @skin))
                :editor/get-viewport
                #(Stage/.getViewport @editor-stage)
                :editor/add-actor!
                #(Stage/.addActor @editor-stage ^Actor %)
                :editor/sound-names
                (fn [] (keys @sounds))
                :editor/play-sound!
                (fn [sound-name] 
                  (Sound/.play (safe-get @sounds sound-name)))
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
                                                                     (for [widget (filter (comp vector? #(Actor/.getUserObject %)) (Group/.getChildren widget))
                                                                           :let [[k _] (Actor/.getUserObject widget)]]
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
                                                                (let [window (-> (Stage/.getRoot @editor-stage)
                                                                                 (Group/.findActor "moon.ui.clojure.editor-window"))
                                                                      map-widget-table (Group/.findActor window "moon.db.schema.map.ui.widget")
                                                                      property (widget-value schema map-widget-table)]
                                                                  (Actor/.remove window)
                                                                  (Stage/.addActor @editor-stage (property-editor-window property))))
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
                                                                                       (Actor/.setUserObject widget [k v])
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
                                       scroll-pane-height (Viewport/.getWorldHeight (Stage/.getViewport @editor-stage))
                                       property-id (:property/id property)
                                       with-window-close (fn [f]
                                                           (fn [actor]
                                                             (try
                                                               (swap! db f)
                                                               (Actor/.remove (Actor/.firstAscendant actor Window))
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
                                       window (Window. "[SKY]Property[]" ^Skin @skin)]
                                   (Cell/.pad (Table/.defaults window) (float 5))
                                   (let [c (Table/.add window ^Actor (ScrollPane. ^Actor table ^Skin @skin))]
                                     (Cell/.width c (float (+ (Actor/.getWidth table) 50)))
                                     (Cell/.height c (float (min (- scroll-pane-height 50)
                                                     (Actor/.getHeight table)))))
                                   (Table/.row window)
                                   (Layout/.pack window)
                                   (Table/.add (.getTitleTable ^Window window) ^Actor (doto (TextButton. "X" ^Skin @skin)
                                           (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (Actor/.remove window))))))
                                   (.setModal window true)
                                   (Group/.addActor window (proxy [Actor] []
                                                        (act [delta]
                                                          (when (Input/.isKeyJustPressed Gdx/input Input$Keys/ENTER)
                                                            (on-save this))
                                                          (let [^Actor this this]
                                                            (proxy-super act delta)))
                                                        (draw [_batch _parent-alpha])))
                                   (Actor/.setName window "moon.ui.clojure.editor-window")
                                   window))
        main-window (fn []
                      (let [window (Window. "Edit" ^Skin @skin)]
                        (doseq [property-type property-types]
                          (Table/.add window ^Actor (doto (TextButton. ^String (str/capitalize (name property-type)) ^Skin @skin)
                                         (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    (Stage/.addActor @editor-stage
                                                                        (property-overview-window
                                                                          property-type
                                                                          (fn [_actor id]
                                                                            (Stage/.addActor @editor-stage
                                                                                        (property-editor-window ((:editor/get-property editor) id))))
                                                                          editor)))))))
                          (Table/.row window))
                        (Layout/.pack window)
                        window))
        batch (SpriteBatch.)]
         (reset! skin (Skin. ^FileHandle (Files/.internal Gdx/files (:skin editor-config))))
         (set! (.markupEnabled ^BitmapFont$BitmapFontData (BitmapFont/.getData (Skin/.getFont @skin "default-font"))) true)
         (reset! editor-stage (Stage. (ScalingViewport. Scaling/fit (float 1440) (float 900) (OrthographicCamera.)) batch))
         (reset! sounds (into {}
                              (for [path (-> (:sounds editor-config) io/resource slurp edn/read-string)]
                                [path (Audio/.newSound Gdx/audio (Files/.internal Gdx/files path))])))
         (reset! textures (create-textures #(Files/.internal Gdx/files %) 
                                           (:textures editor-config)))
         (Input/.setInputProcessor Gdx/input @editor-stage)
         (Stage/.addActor @editor-stage (main-window))
         {:dispose (fn []
                     (run! #(.dispose ^Disposable %) (vals @sounds))
                     (.dispose ^Disposable batch)
                     (.dispose ^Disposable @skin)
                     (run! #(.dispose ^Disposable %) (vals @textures)))
          :render (fn []
                    (ScreenUtils/clear 0 0 0 0)
                    (Stage/.act @editor-stage)
                    (Stage/.draw @editor-stage))
          :resize (fn [width height]
                    (Viewport/.update (Stage/.getViewport @editor-stage) width height true))}))

(defn -main []
  (let [app (atom nil)]
    (Lwjgl3Application. (reify ApplicationListener
                          (create [_]
                            (reset! app (editor-application)))
                          (dispose [_]
                            ((:dispose @app)))
                          (render [_]
                            ((:render @app)))
                          (resize [_ width height]
                            ((:resize @app) width height))
                          (pause [_])
                          (resume [_]))
                        (doto (Lwjgl3ApplicationConfiguration.)
                          (.setTitle "Editor")
                          (.setWindowedMode 1440 900)
                          (.setForegroundFPS 60)))))
