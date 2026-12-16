(ns gdl.static-tiled-map-tile
  (:import (com.badlogic.gdx.maps.tiled.tiles StaticTiledMapTile))
  (:require [gdl.texture-region :as texture-region]))

(defn create
  [texture-region]
  (StaticTiledMapTile. (texture-region/coerce texture-region)))

(defn copy
  [^StaticTiledMapTile tile]
  (StaticTiledMapTile. tile))
