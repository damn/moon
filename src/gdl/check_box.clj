(ns gdl.check-box
  (:import (com.badlogic.gdx.scenes.scene2d.ui CheckBox))
  (:require [com.github.damn.gdl :as gdl]))

(defn create [^String text skin]
  (CheckBox. text (gdl/as-skin skin)))

(defn checked? [^CheckBox check-box]
  (.isChecked check-box))

(defn set-checked! [^CheckBox check-box checked?]
  (.setChecked check-box checked?))
