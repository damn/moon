(ns gdl.circle
  (:import (com.badlogic.gdx.math Circle)))

(defn coerce ^Circle [x]
  x)

(defn create
  [x y radius]
  (Circle. (float x) (float y) (float radius)))
