(ns com.github.damn.gdx.texture
  (:import (com.badlogic.gdx.graphics Texture))
  (:require [com.github.damn.gdx.file-handle :refer [as-file-handle]]
            [com.github.damn.gdx.pixmap :refer [as-pixmap]]))

(defn texture [file-handle]
  (Texture. (as-file-handle file-handle)))

(defn from-pixmap [pixmap]
  (Texture. (as-pixmap pixmap)))

(defn as-texture ^Texture [x]
  x)

