(ns gdl.texture
  (:import (com.badlogic.gdx.graphics Pixmap Texture))
  (:require [gdl.file-handle :as file-handle]))

(defn create [file-handle]
  (Texture. (file-handle/coerce file-handle)))

(defn from-pixmap [^Pixmap pixmap]
  (Texture. pixmap))

(defn coerce ^Texture [x]
  x)
