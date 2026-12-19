(ns gdl.demo.draw-text
  (:require [com.github.damn.gdl :as gdl :refer [with-drawing]]))

(defn -main []
  (let [viewport-width 1440
        viewport-height 900
        state (atom nil)]
    (gdl/application 
      {:create! (fn []
                  (let [batch (gdl/sprite-batch)
                        font (let [generator (gdl/free-type-font-generator (gdl/internal (gdl/files) "fonts/films.EXL_____.ttf"))
                                   parameter (doto (gdl/font-parameter)
                                               (gdl/set-size! 16)
                                               (gdl/set-min-filter! :texture.filter/linear)
                                               (gdl/set-mag-filter! :texture.filter/linear))
                                   font (gdl/generate-font generator parameter)]
                               (gdl/dispose! generator)
                               (gdl/set-markup-enabled! (gdl/data font) true)
                               font)
                        viewport (gdl/viewport viewport-width
                                               viewport-height
                                               (doto (gdl/orthographic-camera)
                                                 (gdl/set-to-ortho! false viewport-width viewport-height)))]
                    (reset! state 
                            {:batch batch
                             :font font
                             :viewport viewport})))
       :dispose! (fn []
                   (let [{:keys [batch font]} @state]
                     (gdl/dispose! batch)
                     (gdl/dispose! font)))
       :render! (fn []
                  (gdl/clear! 0.08 0.08 0.1 1)
                  (let [{:keys [batch viewport font]} @state]
                    (gdl/set-projection-matrix! batch (gdl/combined (gdl/vp-camera viewport)))
                    (with-drawing batch
                      (gdl/draw! font
                                 batch 
                                 "[RED]red[] [GREEN]green[] [GOLD]gold[]\nNEWLINW\nFOOZBAZ.!"
                                 220
                                 240
                                 0
                                 :align/center
                                 false))))
       :resize! (fn [width height]
                  (gdl/vp-update! (:viewport @state) width height true))
       :pause! (fn [])
       :resume! (fn [])
       :title "draw-text! demo"
       :width 1440
       :height 900
       :fps 60})))
