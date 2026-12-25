(ns quest.cyberdungeon.gdx.texture
  (:import (com.badlogic.gdx.graphics Texture))
  (:require [quest.cyberdungeon.gdx.file-handle :as file-handle]
            [quest.cyberdungeon.gdx.pixmap :as pixmap]))

(defn as
  ^Texture [x]
  x)

(defn create [file-handle]
  (Texture. (file-handle/as file-handle)))

(defn from-pixmap [pixmap]
  (Texture. (pixmap/as pixmap)))
