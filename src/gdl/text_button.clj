(ns gdl.text-button
  (:import (com.badlogic.gdx.scenes.scene2d.ui TextButton))
  (:require [gdl.skin :as skin]))

(defn create [^String text skin]
  (TextButton. text (skin/coerce skin)))
