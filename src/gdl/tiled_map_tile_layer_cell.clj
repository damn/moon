(ns gdl.tiled-map-tile-layer-cell
  (:import (com.badlogic.gdx.maps.tiled TiledMapTileLayer$Cell))
  (:require [gdl.tiled-map-tile :as tiled-map-tile]))

(defn coerce ^TiledMapTileLayer$Cell [x]
  x)

(defn create []
  (TiledMapTileLayer$Cell.))

(defn set-tile!
  [^TiledMapTileLayer$Cell cell tile]
  (.setTile cell (tiled-map-tile/coerce tile)))

(defn get-tile
  [^TiledMapTileLayer$Cell cell]
  (.getTile cell))
