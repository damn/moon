(ns gdl.label
  (:import (com.badlogic.gdx.scenes.scene2d.ui Label))
  (:require [gdl.skin :as skin]))

(defn create [^String text skin]
  (Label. text (skin/coerce skin)))

(defn set-text!
  [^Label label ^String text]
  (.setText label text))

(defn label? [x]
  (instance? Label x))
