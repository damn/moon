(ns quest.cyberdungeon.gdx.file-handle
  (:import (com.badlogic.gdx.files FileHandle))
  (:refer-clojure :exclude [list]))

(defn as 
  ^FileHandle [x]
  x)

(defn list
  [^FileHandle handle]
  (.list handle))

(defn directory?
  [^FileHandle handle]
  (.isDirectory handle))

(defn extension
  [^FileHandle handle]
  (.extension handle))

(defn path
  [^FileHandle handle]
  (.path handle))
