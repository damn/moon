(ns com.github.damn.gdx.file-handle
  (:import (com.badlogic.gdx.files FileHandle)))

(defn as-file-handle 
  ^FileHandle 
  [x]
  x)

(defn fh-list
  [^FileHandle handle]
  (.list handle))

(defn directory?
  [^FileHandle handle]
  (.isDirectory handle))

(defn fh-extension
  [^FileHandle handle]
  (.extension handle))

(defn fh-path
  [^FileHandle handle]
  (.path handle))
