(ns gdl.fit-viewport
  (:import (com.badlogic.gdx.utils.viewport FitViewport))
  (:require [gdl.camera :as camera]))

(defn create
  ([world-width world-height]
   (FitViewport. (float world-width) (float world-height)))
  ([world-width world-height camera]
   (FitViewport. (float world-width) (float world-height) (camera/coerce camera))))
