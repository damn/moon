(ns gdl.skin
  (:import (com.badlogic.gdx.scenes.scene2d.ui Skin))
  (:require [gdl.file-handle :as file-handle]))

(defn create
  [file-handle]
  (Skin. (file-handle/coerce file-handle)))

(defn font [^Skin skin name]
  (.getFont skin name))

(defn coerce ^Skin [x]
  x)
