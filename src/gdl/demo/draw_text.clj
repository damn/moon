(ns gdl.demo.draw-text
  (:require [gdl.align :as align]
            [gdl.application :as application]
            [gdl.batch :as batch]
            [gdl.bitmap-font :as bitmap-font]
            [gdl.bitmap-font.data :as bitmap-font-data]
            [gdl.config :as config]
            [gdl.disposable :as disposable]
            [gdl.files :as files]
            [gdl.fit-viewport :as fit-viewport]
            [gdl.free-type-font-generator :as free-type-font-generator]
            [gdl.free-type-font-generator.parameter :as font-parameter]
            [gdl.orthographic-camera :as orthographic-camera]
            [gdl.screen-utils :as screen-utils]
            [gdl.sprite-batch :as sprite-batch]
            [gdl.state :as state]
            [gdl.texture-filter :as texture-filter]
            [gdl.viewport :as viewport]))

(def ^:dynamic *batch*)
(def ^:dynamic *font*)
(def ^:dynamic *viewport*)

(defn create! []
  (set! *batch* (sprite-batch/create))
  (set! *font*
        (let [generator (free-type-font-generator/create (files/internal (state/files) "fonts/films.EXL_____.ttf"))
              ; coerce parameteers and texture filter?
              parameter (doto (font-parameter/create)
                          (font-parameter/set-size! 16)
                          (font-parameter/set-min-filter! texture-filter/linear)
                          (font-parameter/set-mag-filter! texture-filter/linear))
              font (free-type-font-generator/generate-font generator parameter)]

          ; :refer as dispose? or call on generator itself (yeah better in all cases?)
          (disposable/dispose! generator)

          ; in bitmap-font pass through?
          (bitmap-font-data/set-markup-enabled! (bitmap-font/data font) true)

          font))
  (set! *viewport* (fit-viewport/create 1440  ; how to get init state?
                                        900 
                                        ;coerce camera?
                                        (doto (orthographic-camera/create)
                                          (orthographic-camera/set-to-ortho! false 1440 900)))))

(defn dispose! []
  (disposable/dispose! *batch*)
  (disposable/dispose! *font*))

(defn render! []
  (screen-utils/clear 0.08 0.08 0.1 1)
  ; coerce to matrix?
  ; or full game as one data structure?
  (batch/set-projection-matrix! *batch* (orthographic-camera/combined (viewport/camera *viewport*)))
  ; batch with draw macro?
  (batch/begin *batch*)
  ; keyword params?
  (bitmap-font/draw *font* 
                    *batch* 
                    "[RED]red[] [GREEN]green[] [GOLD]gold[]\nNEWLINW\nFOOZBAZ.!"
                    220
                    240
                    0
                    align/center
                    false)
  (batch/end *batch*))

(defn resize! [width height]
  ; keyword params?
  (viewport/update! *viewport* width height true))

(defn -main []
  ; gdl.lwjgl ns?
  (config/use-glfw-async!)
  (binding [*batch* nil
            *font* nil
            *viewport* nil]
    (application/create {:create! create!
                         :dispose! dispose!
                         :render! render!
                         :resize! resize!
                         :pause! (fn [])
                         :resume! (fn [])}
                        {:title "draw-text! demo"
                         :width 1440
                         :height 900
                         :fps 60})))
