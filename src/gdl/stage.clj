(ns gdl.stage
  (:import (com.badlogic.gdx.scenes.scene2d Stage))
  (:require [gdl.actor :as actor]
            [gdl.batch :as batch]
            [gdl.viewport :as viewport]))

(defn create
  [viewport batch]
  (Stage. (viewport/coerce viewport) 
          (batch/coerce batch)))

(defn add-actor!
  [^Stage stage actor]
  (.addActor stage (actor/coerce actor)))

(defn viewport [^Stage stage]
  (.getViewport stage))

(defn root
  "Returns the root group which holds all actors in the stage."
  [^Stage stage]
  (.getRoot stage))

(defn hit [^Stage stage x y]
  (.hit stage (float x) (float y) true))

(defn act!
  "Calls [act!] with [clojure.com.badlogic.gdx.graphics/delta-time], limited to a minimum of 30fps."
  [^Stage stage]
  (.act stage))

(defn draw! [^Stage stage]
  (.draw stage))
