(ns gdl.text-field
  (:import (com.badlogic.gdx.scenes.scene2d.ui TextField))
  (:require [gdl.skin :as skin]))

(defn create [^String text skin]
  (TextField. text (skin/coerce skin)))

(defn text
  [^TextField text-field]
  (.getText text-field))
