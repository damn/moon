(ns quest.cyberdungeon.gdx.vector2
  (:import (com.badlogic.gdx.math Vector2)))

(defn as 
  ^Vector2 [x]
  x)

(defn create
  [x y]
  (Vector2. x y))

(defn x [v2]
  (.x ^Vector2 v2))

(defn y [v2]
  (.y ^Vector2 v2))

