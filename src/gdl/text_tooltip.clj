(ns gdl.text-tooltip
  (:import (com.badlogic.gdx.scenes.scene2d.ui TextTooltip))
  (:require [gdl.skin :as skin]))

(defn create [^String text skin]
  (TextTooltip. text (skin/coerce skin)))
