(ns quest.cyberdungeon.gdx.texture-region
  (:import (com.badlogic.gdx.graphics.g2d TextureRegion))
  (:require [quest.cyberdungeon.gdx.texture :as texture]))

(defn as
  ^TextureRegion [x]
  x)

(defn create
  ([texture]
   (TextureRegion. (texture/as texture)))
  ([texture x y w h]
   (TextureRegion. (texture/as texture) (int x) (int y) (int w) (int h))))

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
