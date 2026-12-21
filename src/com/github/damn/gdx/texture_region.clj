(ns com.github.damn.gdx.texture-region
  (:import (com.badlogic.gdx.graphics.g2d TextureRegion))
  (:require [com.github.damn.gdx.texture :refer [as-texture]]))

(defn as-region ^TextureRegion [x]
  x)

(defn texture-region
  ([texture]
   (TextureRegion. (as-texture texture)))
  ([texture x y w h]
   (TextureRegion. (as-texture texture) (int x) (int y) (int w) (int h))))

(defn get-texture [^TextureRegion texture-region]
  (.getTexture texture-region))

(defn region-width
  [^TextureRegion texture-region]
  (.getRegionWidth texture-region))

(defn region-height
  [^TextureRegion texture-region]
  (.getRegionHeight texture-region))

(defn u [^TextureRegion texture-region]
  (.getU texture-region))

(defn v [^TextureRegion texture-region]
  (.getV texture-region))

(defn u2 [^TextureRegion texture-region]
  (.getU2 texture-region))

(defn v2 [^TextureRegion texture-region]
  (.getV2 texture-region))
