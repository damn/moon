(ns gdl.intersector
  (:import (com.badlogic.gdx.math Intersector))
  (:require [gdl.circle :as circle]
            [gdl.rectangle :as rectangle]))

(defn overlaps? [circle rectangle]
  (Intersector/overlaps (circle/coerce circle) 
                        (rectangle/coerce rectangle)))
