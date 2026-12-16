(ns gdl.window
  (:refer-clojure :exclude [class])
  (:import (com.badlogic.gdx.scenes.scene2d.ui Window))
  (:require [com.github.damn.gdl :as gdl]))

(def class Window)

(defn create [^String title skin]
  (Window. title (gdl/as-skin skin)))

(defn title-table [^Window window]
  (.getTitleTable window))

(defn title-label [^Window window]
  (.getTitleLabel window))

(defn set-modal! [^Window window modal?]
  (.setModal window modal?))

(defn window? [x]
  (instance? Window x))
