(ns cdq.smoke
  (:require [com.github.damn.gdl :refer [draw-text-demo! levelgen! game! editor!]]))

(defn -main []
  (com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration/useGlfwAsync)
  (draw-text-demo!)
  (levelgen!)
  (game!)
  (editor!))
