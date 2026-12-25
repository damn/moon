(ns quest.cyberdungeon.gdx.align
  (:import (com.badlogic.gdx.utils Align)))

(defn as
  ^Align
  [k]
  (case k
    :align/center Align/center))
