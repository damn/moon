(ns gdl.button
  (:import (com.badlogic.gdx.scenes.scene2d.ui Button)))

(defn button? [x]
  (instance? Button x))

(defn coerce ^Button [x]
  x)
