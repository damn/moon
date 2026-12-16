(ns gdl.text-field
  (:import (com.badlogic.gdx.scenes.scene2d.ui TextField))
  (:require [com.github.damn.gdl :as gdl]))

(defn create [^String text skin]
  (TextField. text (gdl/as-skin skin)))

(defn text
  [^TextField text-field]
  (.getText text-field))
