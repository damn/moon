(ns gdl.demo.levelgen
  (:require [game :refer [all-raw
                          prepare-creature-tiles
                          get-texture-region
                          create-db
                          create-textures
                          create-vampire-level
                          create-uf-caves
                          create-modules-level
                          draw-tiled-map!
                          camera-view-bounds]]
            [clojure.java.io :as io]
            [clojure.edn :as edn]
            [gdl.change-listener :as change-listener]
            [gdl.input :as input]
            [gdl.input-keys :as keys]
            [gdl.layout :as layout]
            [gdl.tiled-map :as tiled-map]
            [gdl.tiled-map-tile-layer :as tiled-map-tile-layer]
            [gdl.map-layers :as map-layers]
            [gdl.map-properties :as map-properties]
            [gdl.stage :as stage]
            [com.github.damn.gdl :as gdl :refer [float-bits white]]
            [gdl.table :as table]
            [gdl.text-button :as text-button]
            [gdl.vector3 :as vector3]
            [gdl.window :as window]))

(defn fit-to-size! [camera tiled-map]
  (let [width (map-properties/get (tiled-map/properties tiled-map) "width")
        height (map-properties/get (tiled-map/properties tiled-map) "height")
        pos (gdl/position camera)
        px (float (/ width 2))
        py (float (/ height 2))
        x-diff (max (- px (float 0)) (- (float width) px))
        y-diff (max (- (float height) py) (- py (float 0)))
        vp-ratio-w (/ (* x-diff 2) (gdl/viewport-width camera))
        vp-ratio-h (/ (* y-diff 2) (gdl/viewport-height camera))]
    (vector3/set-x! pos px)
    (vector3/set-y! pos py)
    (gdl/set-zoom! camera (max vp-ratio-w vp-ratio-h))
    (gdl/update! camera)))

; TODO display live tiledmap data/layers/mouseover-cell/width/height
; actually display the whole runtime data we are intersted in ...

(defn generate-tiled-map [level-fn db textures]
  (let [tiled-map (:tiled-map 
                    (level-fn {:level/creature-properties
                               (prepare-creature-tiles
                                 (all-raw db :properties/creatures)
                                 #(get-texture-region textures %))
                               :textures textures}))]
    (tiled-map-tile-layer/set-visible! (map-layers/get (tiled-map/layers tiled-map) "creatures") true)
    tiled-map))

(defn create! 
  [{:keys [db world-unit-scale width height skin textures stage-w stage-h]}]
  (fn []
    (let [world-width (* width world-unit-scale)
          world-height (* height world-unit-scale)
          files (gdl/files)
          input (gdl/input)
          batch (gdl/sprite-batch)
          skin (gdl/skin (gdl/internal files skin))
          textures (create-textures #(gdl/internal files %) textures)
          camera (doto (gdl/orthographic-camera)
                   (gdl/set-to-ortho! false world-width world-height))
          viewport (gdl/viewport world-width world-height camera)
          tiled-map (atom (generate-tiled-map create-uf-caves db textures))
          stage (doto (gdl/stage (gdl/viewport stage-w stage-h) batch)
                  (stage/add-actor! (let [window (window/create "Edit" skin)] 
                                      (doseq [[label level-fn] [["Vampire" create-vampire-level]
                                                                ["UF Caves" create-uf-caves]
                                                                ["Modules" create-modules-level]]]
                                        (table/add! window (doto (text-button/create (str "Generate " label) skin)
                                                             (gdl/add-listener! (change-listener/create
                                                                                  (fn [_event _actor]
                                                                                    ; oooh! an UI event is a full application event
                                                                                    ; so we should pass it to UI sys
                                                                                    (gdl/dispose! @tiled-map)
                                                                                    (reset! tiled-map (generate-tiled-map level-fn db textures))
                                                                                    (fit-to-size! camera @tiled-map))))))
                                        (table/row! window))
                                      (layout/pack! window)
                                      window)))]
      (input/set-input-processor! input stage)
      (fit-to-size! camera @tiled-map)
      {:dispose! (fn []
                   (gdl/dispose! batch)
                   (gdl/dispose! skin)
                   (run! gdl/dispose! (vals textures))
                   (gdl/dispose! @tiled-map))
       :render! (fn []
                  (gdl/clear! 0 0 0 0) 
                  (gdl/set-projection-matrix! batch (gdl/combined camera))
                  (gdl/begin batch)
                  (draw-tiled-map! @tiled-map
                                   batch
                                   (camera-view-bounds camera)
                                   (constantly (float-bits white))
                                   world-unit-scale)
                  (gdl/end batch)
                  (doseq [[k f] {keys/minus (fn []
                                              (gdl/set-zoom! camera (max 0.1 (+ (gdl/zoom camera) 0.1)))
                                              (gdl/update! camera))
                                 keys/equals (fn []
                                               (gdl/set-zoom! camera (max 0.1 (+ (gdl/zoom camera) -0.1)))
                                               (gdl/update! camera))
                                 keys/left (fn []
                                             (let [pos (gdl/position camera)]
                                               (vector3/set-x! pos (- (vector3/x pos) 1))
                                               (gdl/update! camera)))
                                 keys/right (fn []
                                              (let [pos (gdl/position camera)]
                                                (vector3/set-x! pos (+ (vector3/x pos) 1))
                                                (gdl/update! camera)))
                                 keys/up (fn []
                                           (let [pos (gdl/position camera)]
                                             (vector3/set-y! pos (+ (vector3/y pos) 1))
                                             (gdl/update! camera)))
                                 keys/down (fn []
                                             (let [pos (gdl/position camera)]
                                               (vector3/set-y! pos (- (vector3/y pos) 1))
                                               (gdl/update! camera)))}]
                    (when (input/key-pressed? input k)
                      (f camera)))
                  (stage/act! stage)
                  (stage/draw! stage))
       :resize! (fn [width height]
                  (gdl/vp-update! (stage/viewport stage) width height true)
                  (gdl/vp-update! viewport width height false))})))

(defn- app-config 
  [{:keys [create! title width height fps]}]
  (let [state (atom nil)]
    {:create! (fn []
                (reset! state (create!)))
     :dispose! (fn []
                 ((:dispose! @state))) 
     :render! (fn []
                ((:render! @state))) 
     :resize! (fn [width height]
                ((:resize! @state) width height))
     :pause! (fn [])
     :resume! (fn [])
     :title title
     :width width
     :height height
     :fps fps}))

(defn -main []
  (gdl/application (app-config
                     {:create! (create!
                                 {:db (create-db (-> "schema.edn" io/resource slurp edn/read-string) 
                                                 (-> "properties.edn" io/resource slurp edn/read-string)) 
                                  :world-unit-scale (/ 48)
                                  :width 1440
                                  :height 900
                                  :skin "skin/uiskin.json"
                                  :textures {:folder "resources/"
                                             :extensions #{"png" "bmp"}}
                                  :stage-w 1440
                                  :stage-h 900
                                  }) 
                      :title "Levelgen"
                      :width 1440
                      :height 900
                      :fps 60})))
