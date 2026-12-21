(ns com.github.damn.gdx.audio
  (:import (com.badlogic.gdx Audio))
  (:require [com.github.damn.gdx.file-handle :refer [as-file-handle]]))

(defn new-sound [audio file-handle]
  (Audio/.newSound audio (as-file-handle file-handle)))
