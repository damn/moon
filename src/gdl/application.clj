(ns gdl.application
  (:import (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application))
  (:require [gdl.application.config :as config]
            [gdl.application.listener :as listener]))

(defn create [application]
  (Lwjgl3Application. (listener/coerce application) 
                      (config/coerce application)))
