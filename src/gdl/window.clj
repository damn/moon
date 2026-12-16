(ns gdl.window
  (:refer-clojure :exclude [class])
  (:import (com.badlogic.gdx.scenes.scene2d.ui Window))
  (:require [gdl.skin :as skin]))

(def class Window)

(defn create [^String title skin]
  (Window. title (skin/coerce skin)))

(defn title-table [^Window window]
  (.getTitleTable window))

(defn title-label [^Window window]
  (.getTitleLabel window))

(defn set-modal! [^Window window modal?]
  (.setModal window modal?))

(defn window? [x]
  (instance? Window x))
