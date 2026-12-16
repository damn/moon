(ns gdl.text-tooltip
  (:import (com.badlogic.gdx.scenes.scene2d.ui TextTooltip))
  (:require [com.github.damn.gdl :as gdl]))

(defn create [^String text skin]
  (TextTooltip. text (gdl/as-skin skin)))
