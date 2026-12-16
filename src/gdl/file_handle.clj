(ns gdl.file-handle
  (:import (com.badlogic.gdx.files FileHandle))
  (:refer-clojure :exclude [list]))

(defn coerce ^FileHandle [x]
  x)

(defn list
  "Returns the paths to the children of this directory. Returns an empty list if this file handle represents a file and not a
  directory. On the desktop, an internal handle to a directory on the classpath will return a zero length
  array."
  [^FileHandle handle]
  (.list handle))

(defn directory?
  "Returns true if this file is a directory. Always returns false for classpath files. On Android, an
  internal handle to an empty directory will return false. On the desktop, an internal
  handle to a directory on the classpath will return false."
  [^FileHandle handle]
  (.isDirectory handle))

(defn extension
  "Returns the file extension (without the dot) or an empty string if the file name doesn't contain a dot."
  [^FileHandle handle]
  (.extension handle))

(defn path
  "Returns the path of the file as specified on construction, e.g. Gdx.files.internal(\"dir/file.png\") -> dir/file.png.
   backward slashes will be replaced by forward slashes."
  [^FileHandle handle]
  (.path handle))
