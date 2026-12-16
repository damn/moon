(ns gdl.application
  (:import (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application))
  (:require [gdl.config :as config]
            [gdl.listener :as listener]))

(defn create [listener config]
  (Lwjgl3Application. (listener/coerce listener) 
                      (config/coerce config)))
