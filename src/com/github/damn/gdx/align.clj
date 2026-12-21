(ns com.github.damn.gdx.align
  (:import (com.badlogic.gdx.utils Align)))

(defn k->align 
  ^Align
  [k]
  (case k
    :align/center Align/center))

