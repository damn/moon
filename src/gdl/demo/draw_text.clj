(ns gdl.demo.draw-text
  (:require [gdl.application :as application]

            ; noch spritebatch 
            [gdl.batch :as batch]

            ; as one?
            [gdl.bitmap-font :as bitmap-font]
            [gdl.bitmap-font.data :as bitmap-font-data]

            ; use proper fn? or refer?
            [gdl.disposable :as disposable]

            ; ?
            [gdl.files :as files]

            ; 2 viewports?
            [gdl.fit-viewport :as fit-viewport]

            ; 2 this?
            [gdl.free-type-font-generator :as free-type-font-generator]
            [gdl.free-type-font-generator.parameter :as font-parameter]

            ; sep?
            [gdl.orthographic-camera :as orthographic-camera]

            ; graphics?
            [gdl.screen-utils :as screen-utils]

            ; pass impls? create & protocols?
            [gdl.sprite-batch :as sprite-batch]

            ; ? 
            [com.github.damn.gdl :as gdl]

            ; coerce
            [gdl.texture-filter :as texture-filter]

            ; protocol?
            [gdl.viewport :as viewport]))

(def font-path "fonts/films.EXL_____.ttf")
(def font-size 16)
(def viewport-width 1440)
(def viewport-height 900)
(def enable-markup? true)

(def ^:dynamic *batch*)

(defn init-batch! []
  (set! *batch* (sprite-batch/create)))

(defn dispose-batch! []
  (disposable/dispose! *batch*))

(def ^:dynamic *font*)

(defn init-font! []
  (set! *font*
        (let [generator (free-type-font-generator/create (files/internal (gdl/files) font-path))
              parameter (doto (font-parameter/create)
                          (font-parameter/set-size! font-size)
                          (font-parameter/set-min-filter! texture-filter/linear)
                          (font-parameter/set-mag-filter! texture-filter/linear))
              font (free-type-font-generator/generate-font generator parameter)]
          (disposable/dispose! generator)
          (bitmap-font-data/set-markup-enabled! (bitmap-font/data font) enable-markup?)
          font)))

(defn dispose-font! []
  (disposable/dispose! *font*))

(def ^:dynamic *viewport*)

(defn init-viewport! []
  (set! *viewport* (fit-viewport/create viewport-width
                                        viewport-height
                                        (doto (orthographic-camera/create)
                                          (orthographic-camera/set-to-ortho! false viewport-width viewport-height)))))

(defn create! []
  (init-batch!)
  (init-font!)
  (init-viewport!))

(defn dispose! []
  (dispose-batch!)
  (dispose-font!))

(defn clear! []
  (screen-utils/clear 0.08 0.08 0.1 1))

(defn set-projection-matrix! []
  (batch/set-projection-matrix! *batch* (orthographic-camera/combined (viewport/camera *viewport*))))

(defn draw-text! []
  (bitmap-font/draw *font* 
                    *batch* 
                    "[RED]red[] [GREEN]green[] [GOLD]gold[]\nNEWLINW\nFOOZBAZ.!"
                    220
                    240
                    0
                    :align/center
                    false))

(defmacro with-drawing [& body]
  `(do
     (batch/begin *batch*)
     ~@body
     (batch/end *batch*)))

(defn render! []
  (clear!)
  (set-projection-matrix!)
  (with-drawing 
    (draw-text!)))

(defn resize-viewport! [width height]
  (viewport/update! *viewport* width height true))

(defn resize! [width height]
  (resize-viewport! width height))

(defn -main []
  (binding [*batch* nil
            *font* nil
            *viewport* nil]
    (application/create {:create! create!
                         :dispose! dispose!
                         :render! render!
                         :resize! resize!
                         :pause! (fn [])
                         :resume! (fn [])
                         :title "draw-text! demo"
                         :width 1440
                         :height 900
                         :fps 60})))
