(ns cdq.levelgen
  (:import (com.badlogic.gdx ApplicationListener Files Gdx Input Input$Keys)
           (com.badlogic.gdx.files FileHandle)
           (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application Lwjgl3ApplicationConfiguration)
           (com.badlogic.gdx.graphics OrthographicCamera)
           (com.badlogic.gdx.graphics.g2d SpriteBatch)
           (com.badlogic.gdx.math Matrix4 Vector3)
           (com.badlogic.gdx.maps MapProperties MapLayers)
           (com.badlogic.gdx.maps.tiled TiledMap TiledMapTileLayer)
           (com.badlogic.gdx.scenes.scene2d Actor Stage)
           (com.badlogic.gdx.scenes.scene2d.ui Label ScrollPane Skin Table Cell TextButton Tree Tree$Node Window)
           (com.badlogic.gdx.scenes.scene2d.utils ChangeListener ClickListener Layout)
           (com.badlogic.gdx.utils.viewport ScalingViewport Viewport)
           (com.badlogic.gdx.utils Disposable ScreenUtils Scaling))
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [com.github.damn.gdl :refer [all-raw
                                         camera-view-bounds
                                         create-db
                                         create-modules-level
                                         create-textures
                                         create-uf-caves
                                         create-vampire-level
                                         draw-tiled-map!
                                         get-texture-region
                                         prepare-creature-tiles]]))

(defn fit-to-size! [camera tiled-map]
  (let [width (MapProperties/.get ^MapProperties (TiledMap/.getProperties tiled-map) "width")
        height (MapProperties/.get ^MapProperties (TiledMap/.getProperties tiled-map) "height")
        pos (.position ^OrthographicCamera camera)
        px (float (/ width 2))
        py (float (/ height 2))
        x-diff (max (- px (float 0)) (- (float width) px))
        y-diff (max (- (float height) py) (- py (float 0)))
        vp-ratio-w (/ (* x-diff 2) (.viewportWidth ^OrthographicCamera camera))
        vp-ratio-h (/ (* y-diff 2) (.viewportHeight ^OrthographicCamera camera))]
    (set! (.x ^Vector3 pos) px)
    (set! (.y ^Vector3 pos) py)
    (set! (.zoom ^OrthographicCamera camera) (max vp-ratio-w vp-ratio-h))
    (.update ^OrthographicCamera camera)))

(defn generate-tiled-map [level-fn db textures]
  (let [tiled-map (:tiled-map 
                    (level-fn {:level/creature-properties
                               (prepare-creature-tiles
                                 (all-raw db :properties/creatures)
                                 #(get-texture-region textures %))
                               :textures textures}))]
    (TiledMapTileLayer/.setVisible (MapLayers/.get ^MapLayers (TiledMap/.getLayers tiled-map) "creatures") true)
    tiled-map))

(defn tree-node ^Tree$Node [actor]
  (proxy [Tree$Node] [actor]))

(def white [1 1 1 1])

(defn levelgen-application 
  [{:keys [db world-unit-scale width height skin textures stage-w stage-h]}]
  (let [world-width (* width world-unit-scale)
        world-height (* height world-unit-scale)
        files Gdx/files
        input Gdx/input
        batch (SpriteBatch.)
        skin (Skin. ^FileHandle (Files/.internal files skin))
        textures (create-textures #(Files/.internal files %) textures)
        camera (doto (OrthographicCamera.)
                 (.setToOrtho false (float world-width) (float world-height)))
        viewport (ScalingViewport. Scaling/fit (float world-width) (float world-height) camera)
        tiled-map (atom (generate-tiled-map create-uf-caves db textures))
        stage (Stage. (ScalingViewport. Scaling/fit (float stage-w) (float stage-h) (OrthographicCamera.)) batch)]
    (Stage/.addActor stage (let [^Window window (Window. "Tree" ^Skin skin)
                            ^Tree tree (Tree. ^Skin skin)
                            pane (ScrollPane. ^Actor tree ^Skin skin)
                            fit-window! (fn []
                                          (Layout/.pack window)
                                          (.setSize window
                                                    (float (min (.getWidth window) (- stage-w 40)))
                                                    (float (min (.getHeight window) (- stage-h 40)))))]
                        (.add tree (let [^Tree$Node node (tree-node (Label. "db" ^Skin skin))]
                                     ; all properties!
                                     #_(doseq [k (keys db)]
                                       (.add node (tree-node (Label. ^String (name k) ^Skin skin))))
                                     node))
                        (.add tree (tree-node (Label. "files" ^Skin skin)))
                        (.add tree (tree-node (Label. "input" ^Skin skin)))
                        (.add tree (let [^Tree$Node node (tree-node (Label. "batch" ^Skin skin))]
                                     (doseq [k (keys (bean batch))]
                                       (.add node (tree-node (Label. ^String (name k) ^Skin skin))))
                                     node))
                        (.add tree (tree-node (Label. "world-unit-scale" ^Skin skin)))
                        (.add tree (tree-node (Label. "skin" ^Skin skin)))
                        (.add tree (tree-node (Label. "textures" ^Skin skin)))
                        (.add tree (tree-node (Label. "camera" ^Skin skin)))
                        (.add tree (tree-node (Label. "viewport" ^Skin skin)))
                        (.add tree (let [^Tree$Node node (tree-node (Label. ^String (str "tiled-map" "-" (class @tiled-map)) ^Skin skin))
                                         data (bean @tiled-map)]
                                     (println data)
                                     (doseq [[k v] data]
                                       (.add node (tree-node (Label. ^String (str (name k) " - " (class v)) ^Skin skin))))
                                     node))
                        (.add tree (tree-node (Label. "stage" ^Skin skin)))
                        (Actor/.addListener tree
                                           (proxy [ClickListener] []
                                             (clicked [_event _x _y]
                                               (fit-window!))))
                        (doto (Table/.add window ^Actor pane)
                          (Cell/.expand)
                          (Cell/.fillX)
                          (Cell/.fillY))
                        (.setResizable window true)
                        (fit-window!)
                        (Actor/.setPosition window (float 40) (float 40))
                        window))
    (Stage/.addActor stage (let [window (Window. "Edit" ^Skin skin)] 
                        (doseq [[label level-fn] [["Vampire" create-vampire-level]
                                                  ["UF Caves" create-uf-caves]
                                                  ["Modules" create-modules-level]]]
                          (Table/.add window ^Actor (doto (TextButton. ^String (str "Generate " label) ^Skin skin)
                                              (Actor/.addListener (proxy [ChangeListener] []
  (changed [_event _actor]
    ; oooh! an UI event is a full application event
                                                                     ; so we should pass it to UI sys
                                                                     (.dispose ^Disposable @tiled-map)
                                                                     (reset! tiled-map (generate-tiled-map level-fn db textures))
                                                                     (fit-to-size! camera @tiled-map))))))
                          (Table/.row window))
                        (Layout/.pack window)
                        window))
    (Input/.setInputProcessor input stage)
    (fit-to-size! camera @tiled-map)
    {:dispose (fn []
                (.dispose ^Disposable batch)
                (.dispose ^Disposable skin)
                (run! #(.dispose ^Disposable %) (vals textures))
                (.dispose ^Disposable @tiled-map))
     :render (fn []
               (ScreenUtils/clear 0 0 0 0) 
               (SpriteBatch/.setProjectionMatrix batch ^Matrix4 (.combined ^OrthographicCamera camera))
               (SpriteBatch/.begin batch)
               (draw-tiled-map! @tiled-map
                                batch
                                (camera-view-bounds camera)
                                (constantly white)
                                world-unit-scale)
               (SpriteBatch/.end batch)
               (doseq [[k f] {Input$Keys/MINUS (fn [camera]
                                           (set! (.zoom ^OrthographicCamera camera) (max 0.1 (+ (.zoom ^OrthographicCamera camera) 0.1)))
                                           (.update ^OrthographicCamera camera))
                              Input$Keys/EQUALS (fn [camera]
                                            (set! (.zoom ^OrthographicCamera camera) (max 0.1 (+ (.zoom ^OrthographicCamera camera) -0.1)))
                                            (.update ^OrthographicCamera camera))
                              Input$Keys/LEFT (fn [camera]
                                          (let [pos (.position ^OrthographicCamera camera)]
                                            (set! (.x ^Vector3 pos) (- (.x ^Vector3 pos) 1))
                                            (.update ^OrthographicCamera camera)))
                              Input$Keys/RIGHT (fn [camera]
                                           (let [pos (.position ^OrthographicCamera camera)]
                                             (set! (.x ^Vector3 pos) (+ (.x ^Vector3 pos) 1))
                                             (.update ^OrthographicCamera camera)))
                              Input$Keys/UP (fn [camera]
                                        (let [pos (.position ^OrthographicCamera camera)]
                                          (set! (.y ^Vector3 pos) (+ (.y ^Vector3 pos) 1))
                                          (.update ^OrthographicCamera camera)))
                              Input$Keys/DOWN (fn [camera]
                                          (let [pos (.position ^OrthographicCamera camera)]
                                            (set! (.y ^Vector3 pos) (- (.y ^Vector3 pos) 1))
                                            (.update ^OrthographicCamera camera)))}]
                 (when (Input/.isKeyPressed input k)
                   (f camera)))
               (Stage/.act stage)
               (Stage/.draw stage))
     :resize (fn [width height]
               (Viewport/.update (Stage/.getViewport stage) width height true)
               (Viewport/.update viewport width height false))}))

(defn -main []
  (let [app (atom nil)]
    (Lwjgl3Application. (reify ApplicationListener
                          (create [_]
                            (reset! app (levelgen-application
                                          {:db (create-db (-> "schema.edn" io/resource slurp edn/read-string)
                                                          (-> "properties.edn" io/resource slurp edn/read-string))
                                           :world-unit-scale (/ 48)
                                           :width 1440
                                           :height 900
                                           :skin "skin/uiskin.json"
                                           :textures {:folder "resources/"
                                                      :extensions #{"png" "bmp"}}
                                           :stage-w 1440
                                           :stage-h 900})))
                          (dispose [_]
                            ((:dispose @app)))
                          (render [_]
                            ((:render @app)))
                          (resize [_ width height]
                            ((:resize @app) width height))
                          (pause [_])
                          (resume [_]))
                        (doto (Lwjgl3ApplicationConfiguration.)
                          (.setTitle "Levelgen")
                          (.setWindowedMode 1440 900)
                          (.setForegroundFPS 60)))))
