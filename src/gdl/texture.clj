(ns gdl.texture
  (:import (com.badlogic.gdx.graphics Texture))
  (:require [gdl.file-handle :as file-handle]
            [gdl.pixmap :as pixmap]))

(defn create [file-handle]
  (Texture. (file-handle/coerce file-handle)))

(defn from-pixmap [pixmap]
  (Texture. (pixmap/coerce pixmap)))

(defn coerce ^Texture [x]
  x)
