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
            [gdl.application :as application]
            [gdl.actor :as actor]
            [gdl.batch :as batch]
            [gdl.color :as color]
            [gdl.config :as config]
            [gdl.change-listener :as change-listener]
            [gdl.disposable :as disposable]
            [gdl.files :as files]
            [gdl.fit-viewport :as fit-viewport]
            [gdl.input :as input]
            [gdl.input-keys :as keys]
            [gdl.layout :as layout]
            [gdl.orthographic-camera :as orthographic-camera]
            [gdl.tiled-map :as tiled-map]
            [gdl.tiled-map-tile-layer :as tiled-map-tile-layer]
            [gdl.map-layers :as map-layers]
            [gdl.map-properties :as map-properties]
            [gdl.screen-utils :as screen-utils]
            [gdl.sprite-batch :as sprite-batch]
            [gdl.stage :as stage]
            [gdl.state :as state]
            [gdl.skin :as skin]
            [gdl.table :as table]
            [gdl.text-button :as text-button]
            [gdl.vector3 :as vector3]
            [gdl.viewport :as viewport]
            [gdl.window :as window]))

(def world-unit-scale (/ 48))
(def world-width (* 1440 world-unit-scale))
(def world-height (* 900 world-unit-scale))
(def tiled-map-color-setter (constantly (color/float-bits color/white)))
(def skin-path "skin/uiskin.json")
(def db (create-db (-> "schema.edn" io/resource slurp edn/read-string) 
                   (-> "properties.edn" io/resource slurp edn/read-string)))

(def ^:dynamic *batch*)
(def ^:dynamic *skin*)
(def ^:dynamic *textures*)
(def ^:dynamic *viewport*)
(def ^:dynamic *tiled-map*)
(def ^:dynamic *stage*)

(defn- text-button [label on-click!]
  (doto (text-button/create label *skin*)
    (actor/add-listener! (change-listener/create
                           (fn [_event _actor]
                             (on-click!))))))

(defn fit-to-size! [camera width height]
  (let [pos (orthographic-camera/position camera)
        px (float (/ width 2))
        py (float (/ height 2))
        x-diff (max (- px (float 0)) (- (float width) px))
        y-diff (max (- (float height) py) (- py (float 0)))
        vp-ratio-w (/ (* x-diff 2) (orthographic-camera/viewport-width camera))
        vp-ratio-h (/ (* y-diff 2) (orthographic-camera/viewport-height camera))]
    (vector3/set-x! pos px)
    (vector3/set-y! pos py)
    (orthographic-camera/set-zoom! camera (max vp-ratio-w vp-ratio-h))
    (orthographic-camera/update! camera)))

(defn adjust-camera! []
  (fit-to-size! (viewport/camera *viewport*)
                (map-properties/get (tiled-map/properties *tiled-map*) "width")
                (map-properties/get (tiled-map/properties *tiled-map*) "height")))


(defn generate-level [level-fn]
  (let [tiled-map (:tiled-map 
                    (level-fn {:level/creature-properties
                               (prepare-creature-tiles
                                 (all-raw db :properties/creatures)
                                 #(get-texture-region *textures* %))
                               :textures *textures*}))]
    (tiled-map-tile-layer/set-visible! (map-layers/get (tiled-map/layers tiled-map) "creatures") true)
    tiled-map))

(defn create! []
  (set! *batch* (sprite-batch/create))
  (set! *skin* (skin/create (files/internal (state/files) skin-path)))
  (set! *textures* (create-textures #(files/internal (state/files) %)
                                    {:folder "resources/"
                                     :extensions #{"png" "bmp"}}))
  (set! *viewport* (fit-viewport/create world-width
                                        world-height
                                        (doto (orthographic-camera/create)
                                          (orthographic-camera/set-to-ortho! false
                                                                             world-width
                                                                             world-height))))
  (set! *stage* (doto (stage/create (fit-viewport/create 1440 900) *batch*)
                  (stage/add-actor! (let [window (window/create "Edit" *skin*)] 
                                      (doseq [[label level-fn] [["Vampire" create-vampire-level]
                                                                ["UF Caves" create-uf-caves]
                                                                ["Modules" create-modules-level]]]
                                        (table/add! window (text-button (str "Generate " label)
                                                                        (fn []
                                                                          (disposable/dispose! *tiled-map*)
                                                                          (set! *tiled-map* (generate-level level-fn))
                                                                          (adjust-camera!))))
                                        (table/row! window))
                                      (layout/pack! window)
                                      window))))
  (input/set-input-processor! (state/input) *stage*) 
  (set! *tiled-map* (generate-level create-uf-caves)) 
  (adjust-camera!))

(defn dispose! []
  (disposable/dispose! *batch*)
  (disposable/dispose! *skin*)
  (run! disposable/dispose! (vals *textures*))
  (disposable/dispose! *tiled-map*))

(defn render! []
  (screen-utils/clear 0 0 0 0) 
  (batch/set-projection-matrix! *batch* (orthographic-camera/combined (viewport/camera *viewport*)))
  (batch/begin *batch*)
  (draw-tiled-map! *tiled-map*
                   *batch*
                   (camera-view-bounds (viewport/camera *viewport*))
                   tiled-map-color-setter
                   world-unit-scale)
  (batch/end *batch*)
  (doseq [[k f] {keys/minus (fn [camera]
                              (orthographic-camera/set-zoom! camera (max 0.1 (+ (orthographic-camera/zoom camera) 0.1)))
                              (orthographic-camera/update! camera))
                 keys/equals (fn [camera]
                               (orthographic-camera/set-zoom! camera (max 0.1 (+ (orthographic-camera/zoom camera) -0.1)))
                               (orthographic-camera/update! camera))
                 keys/left (fn [camera]
                             (let [pos (orthographic-camera/position camera)]
                               (vector3/set-x! pos (- (vector3/x pos) 1))
                               (orthographic-camera/update! camera)))
                 keys/right (fn [camera]
                             (let [pos (orthographic-camera/position camera)]
                                (vector3/set-x! pos (+ (vector3/x pos) 1))
                                (orthographic-camera/update! camera)))
                 keys/up (fn [camera]
                           (let [pos (orthographic-camera/position camera)]
                             (vector3/set-y! pos (+ (vector3/y pos) 1))
                             (orthographic-camera/update! camera)))
                 keys/down (fn [camera]
                             (let [pos (orthographic-camera/position camera)]
                               (vector3/set-y! pos (- (vector3/y pos) 1))
                               (orthographic-camera/update! camera)))}]
    (when (input/key-pressed? (state/input) k)
      (f (viewport/camera *viewport*))))
  (stage/act! *stage*)
  (stage/draw! *stage*))

(defn resize! [width height]
  (viewport/update! (stage/viewport *stage*) width height true)
  (viewport/update! *viewport* width height false))

(defn -main []
  (config/use-glfw-async!)
  (binding [*batch* nil
            *skin* nil
            *textures* nil
            *viewport* nil
            *tiled-map* nil
            *stage* nil]
    (application/create {:create! create!
                         :dispose! dispose! 
                         :render! render! 
                         :resize! resize!
                         :pause! (fn [])
                         :resume! (fn [])}
                        {:title "Levelgen", 
                         :width 1440, 
                         :height 900, 
                         :fps 60})))
