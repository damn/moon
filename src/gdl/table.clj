(ns gdl.table
  (:import (com.badlogic.gdx.scenes.scene2d.ui Table))
  (:require [gdl.actor :as actor]))

(defn create []
  (Table.))

(defn add! [^Table table actor]
  (.add table (actor/coerce actor)))

(defn row! [^Table table]
  (.row table))

(defn defaults [^Table table]
  (.defaults table))

(defn set-fill-parent! [^Table table flag?]
  (.setFillParent table flag?))
