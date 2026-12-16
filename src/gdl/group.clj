(ns gdl.group
  (:import (com.badlogic.gdx.scenes.scene2d Group))
  (:require [gdl.actor :as actor]))

(defn create []
  (Group.))

(defn add-actor!
  [^Group group actor]
  (.addActor group (actor/coerce actor)))

(defn find-actor [^Group group actor-name]
  (.findActor group actor-name))

(defn children
  [^Group group]
  (.getChildren group))

(defn clear-children!
  [^Group group]
  (.clearChildren group))
