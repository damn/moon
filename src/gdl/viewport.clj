(ns gdl.viewport
  (:import (com.badlogic.gdx.utils.viewport Viewport))
  (:require [gdl.vector2 :as vector2]))

(defn coerce ^Viewport [x]
  x)

(defn world-width [^Viewport viewport]
  (.getWorldWidth viewport))

(defn world-height [^Viewport viewport]
  (.getWorldHeight viewport))

(defn camera [^Viewport viewport]
  (.getCamera viewport))

(defn unproject! [^Viewport viewport v2]
  (.unproject viewport (vector2/coerce v2)))

(defn update! [^Viewport viewport width height center-camera?]
  (.update viewport width height center-camera?))
