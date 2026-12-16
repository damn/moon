(ns gdl.check-box
  (:import (com.badlogic.gdx.scenes.scene2d.ui CheckBox))
  (:require [gdl.skin :as skin]))

(defn create [^String text skin]
  (CheckBox. text (skin/coerce skin)))

(defn checked? [^CheckBox check-box]
  (.isChecked check-box))

(defn set-checked! [^CheckBox check-box checked?]
  (.setChecked check-box checked?))
