(ns gdl.static-tiled-map-tile
  (:import (com.badlogic.gdx.maps.tiled.tiles StaticTiledMapTile))
  (:require [com.github.damn.gdl :as gdl]))

(defn create
  [texture-region]
  (StaticTiledMapTile. (gdl/as-region texture-region)))

(defn copy
  [^StaticTiledMapTile tile]
  (StaticTiledMapTile. tile))
