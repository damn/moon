(ns quest.cyberdungeon.gdx.skin
  (:import (com.badlogic.gdx.scenes.scene2d.ui Skin))
  (:require [quest.cyberdungeon.gdx.file-handle :as file-handle]))

(defn as 
  ^Skin [x]
  x)

(defn create
  [file-handle]
  (Skin. (file-handle/as file-handle)))

(defn get-font [^Skin skin name]
  (.getFont skin name))
