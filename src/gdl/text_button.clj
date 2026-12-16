(ns gdl.text-button
  (:import (com.badlogic.gdx.scenes.scene2d.ui TextButton))
  (:require [com.github.damn.gdl :as gdl]))

(defn create [^String text skin]
  (TextButton. text (gdl/as-skin skin)))
