(ns com.github.damn.gdx.graphics
  (:import (com.badlogic.gdx Graphics)))

(defn frames-per-second
  [^Graphics graphics]
  (.getFramesPerSecond graphics))

(defn new-cursor
  [^Graphics graphics pixmap hotspot-x hotspot-y]
  (.newCursor graphics pixmap hotspot-x hotspot-y))

(defn set-cursor!
  [^Graphics graphics cursor]
  (.setCursor graphics cursor))

(defn get-delta-time [graphics]
  (Graphics/.getDeltaTime graphics))
