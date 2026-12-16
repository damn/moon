(ns gdl.image
  (:import (com.badlogic.gdx.scenes.scene2d.ui Image))
  (:require [gdl.drawable :as drawable]
            [com.github.damn.gdl :as gdl]))

(defn create-from-texture
  [texture]
  (Image. (gdl/as-texture texture)))

(defn create-from-drawable
  [drawable]
  (Image. (drawable/coerce drawable)))

(defn create-from-texture-region
  [texture-region]
  (Image. (gdl/as-region texture-region)))

(defn set-drawable!
  [^Image image drawable]
  (.setDrawable image (drawable/coerce drawable)))
