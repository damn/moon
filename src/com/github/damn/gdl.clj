(ns com.github.damn.gdl
  (:import (com.badlogic.gdx ApplicationListener Gdx)
           (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application Lwjgl3ApplicationConfiguration)
           (com.badlogic.gdx.graphics.g2d SpriteBatch)
           (com.badlogic.gdx.scenes.scene2d Group Stage)
           (com.badlogic.gdx.scenes.scene2d.ui ScrollPane Table))
  (:require [gdl.actor :as actor]
            [gdl.batch :as batch]
            [gdl.group :as group]
            [gdl.skin :as skin]
            [gdl.stage :as stage]
            [gdl.table :as table]
            [gdl.viewport :as viewport]))

(defn audio []
  Gdx/audio)

(defn files []
  Gdx/files)

(defn input []
  Gdx/input)

(defn graphics []
  Gdx/graphics)

(defn application-listener
  ^ApplicationListener 
  [{:keys [create! dispose! render! resize! pause! resume!]}]
  (reify ApplicationListener
    (create [_]
      (create!))
    (dispose [_]
      (dispose!))
    (render [_]
      (render!))
    (resize [_ width height]
      (resize! width height))
    (pause [_]
      (pause!))
    (resume [_]
      (resume!))))

(defn lwjgl3-application-configuration
  ^Lwjgl3ApplicationConfiguration 
  [{:keys [title 
           width 
           height 
           fps]}]
  (doto (Lwjgl3ApplicationConfiguration.)
    (.setTitle title)
    (.setWindowedMode width height)
    (.setForegroundFPS fps)))

(defn application [application]
  (Lwjgl3Application. (application-listener application) 
                      (lwjgl3-application-configuration application)))

(defn sprite-batch []
  (SpriteBatch.))

(defn group []
  (Group.))

(extend-type Group
  group/Group
  (add-actor! [group actor]
    (.addActor group (actor/coerce actor)))
  (find-actor [group actor-name]
    (.findActor group actor-name))
  (children [group]
    (.getChildren group))
  (clear-children! [group]
    (.clearChildren group)))

(defn scroll-pane [actor skin]
  (ScrollPane. (actor/coerce actor) (skin/coerce skin)))

(defn stage
  [viewport batch]
  (Stage. (viewport/coerce viewport) 
          (batch/coerce batch)))

(extend-type Stage
  stage/Stage
  (add-actor! [stage actor]
    (.addActor stage (actor/coerce actor)))
  (viewport [stage]
    (.getViewport stage))
  (root [stage]
    (.getRoot stage))
  (hit [stage x y]
    (.hit stage (float x) (float y) true))
  (act! [stage]
    (.act stage))
  (draw! [stage]
    (.draw stage)))

(defn table []
  (Table.))

(extend-type Table
  table/Table
  (add! [table actor]
    (.add table (actor/coerce actor)))
  (row! [table]
    (.row table))
  (defaults [table]
    (.defaults table))
  (set-fill-parent! [table flag?]
    (.setFillParent table flag?)))

