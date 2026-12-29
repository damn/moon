(ns cdq.smoke
  (:require [com.github.damn.gdl :refer [levelgen! game! editor!]]))

(defn -main []
  (com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration/useGlfwAsync)
  (levelgen!)
  (game!)
  (editor!))
