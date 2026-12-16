(ns gdl.random
  (:import (java.util Random)))

(defn create []
  (Random.))

(defn next-float [random]
  (Random/.nextFloat random))
