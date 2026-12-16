(ns gdl.map-layers
  (:import (com.badlogic.gdx.maps MapLayers))
  (:refer-clojure :exclude [get])
  (:require [gdl.map-layer :as map-layer]))

(defn get
  [^MapLayers map-layers ^String layer-name]
  (.get map-layers layer-name))

(defn add!
  [^MapLayers map-layers layer]
  (.add map-layers (map-layer/coerce layer)))
