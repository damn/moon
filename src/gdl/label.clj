(ns gdl.label
  (:import (com.badlogic.gdx.scenes.scene2d.ui Label))
  (:require [com.github.damn.gdl :as gdl]))

(defn create [^String text skin]
  (Label. text (gdl/as-skin skin)))

(defn set-text!
  [^Label label ^String text]
  (.setText label text))

(defn label? [x]
  (instance? Label x))
