(ns gdl.audio
  (:import (com.badlogic.gdx Audio))
  (:require [gdl.file-handle :as file-handle]))

(defn new-sound
  [^Audio audio file-handle]
  (.newSound audio (file-handle/coerce file-handle)))
