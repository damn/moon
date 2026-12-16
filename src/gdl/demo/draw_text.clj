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

(defn -main []
  (let [batch (atom nil)
        font (atom nil)
        viewport (atom nil)
        create! (fn []
                  (reset! batch (sprite-batch/create))
                  (reset! font
                          (let [generator (free-type-font-generator/create (files/internal (state/files) "fonts/films.EXL_____.ttf"))
                                parameter (doto (font-parameter/create)
                                            (font-parameter/set-size! 16)
                                            (font-parameter/set-min-filter! texture-filter/linear)
                                            (font-parameter/set-mag-filter! texture-filter/linear))
                                font (free-type-font-generator/generate-font generator parameter)
                                font-data (bitmap-font/data font)]
                            (disposable/dispose! generator)
                            (bitmap-font-data/set-markup-enabled! font-data true)
                            font))
                  (reset! viewport (fit-viewport/create 1440
                                                        900
                                                        (doto (orthographic-camera/create)
                                                          (orthographic-camera/set-to-ortho! false 1440 900)))))
        dispose! (fn []
                   (disposable/dispose! @batch)
                   (disposable/dispose! @font))
        render! (fn []
                  (screen-utils/clear 0.08 0.08 0.1 1)
                  (batch/set-projection-matrix! @batch (orthographic-camera/combined (viewport/camera @viewport)))
                  (batch/begin @batch)
                  (bitmap-font/draw @font 
                                    @batch 
                                    "[RED]red[] [GREEN]green[] [GOLD]gold[]\nNEWLINW\nFOOZBAZ.!"
                                    220
                                    240
                                    0
                                    align/center
                                    false)
                  (batch/end @batch))
        resize! (fn [width height]
                  (viewport/update! @viewport width height true))]
    (config/use-glfw-async!)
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
