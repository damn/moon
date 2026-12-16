(ns com.github.damn.gdl
  (:import (com.badlogic.gdx ApplicationListener Audio Files Gdx)
           (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application Lwjgl3ApplicationConfiguration)
           (com.badlogic.gdx.graphics Camera OrthographicCamera Texture$TextureFilter)
           (com.badlogic.gdx.graphics.g2d Batch BitmapFont BitmapFont$BitmapFontData SpriteBatch)
           (com.badlogic.gdx.graphics.g2d.freetype FreeTypeFontGenerator FreeTypeFontGenerator$FreeTypeFontParameter)
           (com.badlogic.gdx.scenes.scene2d Actor Group Stage)
           (com.badlogic.gdx.scenes.scene2d.ui Button ButtonGroup ScrollPane Table)
           (com.badlogic.gdx.utils.viewport FitViewport Viewport)
           (com.badlogic.gdx.utils Align Disposable ScreenUtils))
  (:refer-clojure :exclude [name])
  (:require [gdl.audio :as audio]
            [gdl.button-group :as button-group]
            [gdl.event-listener :as event-listener]
            [gdl.file-handle :as file-handle]
            [gdl.group :as group]
            [gdl.matrix4 :as matrix4]
            [gdl.skin :as skin]
            [gdl.stage :as stage]
            [gdl.table :as table]
            [gdl.texture :as texture]
            [gdl.texture-region :as texture-region]
            [gdl.touchable :as touchable]
            [gdl.vector2 :as vector2]))

(defprotocol PActor
  (get-width [actor])
  (get-height [actor])
  (get-x [actor])
  (get-y [actor])
  (get-stage [actor])
  (add-listener! [actor listener])
  (remove! [actor])
  (set-touchable! [actor touchable])
  (user-object [actor])
  (set-user-object! [actor obj])
  (name [actor])
  (set-name! [actor name])
  (parent [actor])
  (stage->local-coordinates [actor v2])
  (hit [actor x y touchable?])
  (visible? [actor])
  (set-visible! [actor v])
  (set-position! [actor x y] [actor x y align])
  (first-ascendant [actor class]))

(defn internal [files path]
  (Files/.internal files path))

(defn dispose!
  [^Disposable disposable]
  (.dispose disposable))

(defprotocol Data
  (scale-x [font-data])
  (set-scale! [font-data scale])
  (set-markup-enabled! [font-data bool]))

(defprotocol PBitmapFont
  (data [_])
  (draw! [_ batch text x y target-width align wrap?])
  (line-height [_])
  (set-use-integer-positions! [_ bool]))

(def X1 Batch/X1)
(def Y1 Batch/Y1)
(def C1 Batch/C1)
(def U1 Batch/U1)
(def V1 Batch/V1)
(def X2 Batch/X2)
(def Y2 Batch/Y2)
(def C2 Batch/C2)
(def U2 Batch/U2)
(def V2 Batch/V2)
(def X3 Batch/X3)
(def Y3 Batch/Y3)
(def C3 Batch/C3)
(def U3 Batch/U3)
(def V3 Batch/V3)
(def X4 Batch/X4)
(def Y4 Batch/Y4)
(def C4 Batch/C4)
(def U4 Batch/U4)
(def V4 Batch/V4)

(defprotocol PBatch
  (color [batch])
  (set-color! [batch r g b a])
  (begin [batch])
  (end [batch])
  (set-projection-matrix! [batch matrix])
  (draw [batch texture verts offset count]
        [batch texture-region x y w h]
        [batch texture-region x y origin-x origin-y w h scale-x scale-y rotation]))

(defn clear!
  [r g b a]
  (ScreenUtils/clear r g b a))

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


(defn actor-coerce ^Actor [x]
  x)

(extend-type Group
  group/Group
  (add-actor! [group actor]
    (.addActor group (actor-coerce actor)))
  (find-actor [group actor-name]
    (.findActor group actor-name))
  (children [group]
    (.getChildren group))
  (clear-children! [group]
    (.clearChildren group)))

(defn scroll-pane [actor skin]
  (ScrollPane. (actor-coerce actor) (skin/coerce skin)))

(defn batch-coerce ^Batch [x]
  x)

(defn as-viewport ^Viewport [x]
  x)

(defn stage
  [viewport batch]
  (Stage. (as-viewport viewport) 
          (batch-coerce batch)))

(extend-type Stage
  stage/Stage
  (add-actor! [stage actor]
    (.addActor stage (actor-coerce actor)))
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
    (.add table (actor-coerce actor)))
  (row! [table]
    (.row table))
  (defaults [table]
    (.defaults table))
  (set-fill-parent! [table flag?]
    (.setFillParent table flag?)))

(defn actor [{:keys [act! draw!]}]
  (proxy [Actor] []
    (act [delta]
      (act! this delta)
      (let [^Actor this this]
        (proxy-super act delta)))
    (draw [batch parent-alpha]
      (draw! this batch parent-alpha))))

(defn k->align [k]
  (case k
    :align/center Align/center))

(extend-type Actor
  PActor
  (get-width [actor]
    (.getWidth actor))
  (get-height [actor]
    (.getHeight actor))
  (get-x [actor]
    (.getX actor))
  (get-y [actor]
    (.getY actor))
  (get-stage [actor]
    (.getStage actor))
  (add-listener!
    [actor listener]
    (.addListener actor (event-listener/coerce listener)))
  (remove! [actor]
    (.remove actor))
  (set-touchable!
    [actor touchable]
    (.setTouchable actor (touchable/coerce touchable)))
  (user-object [actor]
    (.getUserObject actor))
  (set-user-object!  [actor obj]
    (.setUserObject actor obj))
  (name [actor]
    (.getName actor))
  (set-name!
    [actor name]
    (.setName actor name))
  (parent [actor]
    (.getParent actor))
  (stage->local-coordinates
    [actor v2]
    (.stageToLocalCoordinates actor (vector2/coerce v2)))
  (hit [actor x y touchable?]
    (.hit actor (float x) (float y) touchable?))
  (visible? [actor]
    (.isVisible actor))
  (set-visible!  [actor v]
    (.setVisible actor v))
  (set-position!
    ([actor x y]
     (.setPosition actor (float x) (float y)))
    ([actor x y align]
     (.setPosition actor (float x) (float y) (k->align align))))
  (first-ascendant [actor class]
    (.firstAscendant actor class)))

(extend-type BitmapFont
  PBitmapFont
  (data [font]
    (.getData font))
  (draw! [font batch text x y target-width align wrap?]
    (.draw font 
           (batch-coerce batch)
           text 
           (float x) 
           (float y) 
           (float target-width) 
           (k->align align) 
           wrap?))
  (line-height [font]
    (.getLineHeight font))
  (set-use-integer-positions! [font v]
    (.setUseIntegerPositions font v)))

(extend-type Audio
  audio/Audio
  (new-sound [audio file-handle]
    (.newSound audio (file-handle/coerce file-handle))))

(extend-type SpriteBatch
  PBatch
  (color [batch]
    (.getColor batch))
  (set-color! [batch r g b a]
    (.setColor batch (float r) (float g) (float b) (float a)))
  (begin [batch]
    (.begin batch))
  (end [batch]
    (.end batch))
  (set-projection-matrix! [batch matrix]
    (.setProjectionMatrix batch (matrix4/coerce matrix)))
  (draw
    ([batch texture verts offset count]
     (.draw batch (texture/coerce texture) ^floats verts (int offset) (int count)))
    ([batch texture-region x y w h]
     (.draw batch (texture-region/coerce texture-region) (float x) (float y) (float w) (float h)))
    ([batch texture-region x y origin-x origin-y w h scale-x scale-y rotation]
     (.draw batch
            (texture-region/coerce texture-region)
            (float x)
            (float y)
            (float origin-x)
            (float origin-y)
            (float w)
            (float h)
            (float scale-x)
            (float scale-y)
            (float rotation)))))

(defn as-camera ^Camera [x]
  x)

(defn viewport
  ([world-width world-height]
   (FitViewport. (float world-width) (float world-height)))
  ([world-width world-height camera]
   (FitViewport. (float world-width) (float world-height) (as-camera camera))))

(extend-type BitmapFont$BitmapFontData
  Data
  (scale-x [font-data]
    (.scaleX font-data))
  (set-scale! [font-data scale]
    (.setScale font-data scale))
  (set-markup-enabled! [font-data v]
    (set! (.markupEnabled font-data) v)))

(defn button-group []
  (doto (ButtonGroup.)
    (.setMaxCheckCount 1)
    (.setMinCheckCount 0)))

(defn coerce-button ^Button [x]
  x)

(extend-type ButtonGroup
  button-group/ButtonGroup
  (add! [button-group button]
    (.add button-group (coerce-button button)))
  (remove! [button-group button]
    (.remove button-group (coerce-button button)))
  (checked [button-group]
    (.getChecked button-group)))

(defn button? [x]
  (instance? Button x))

(defn free-type-font-generator [file-handle]
  (FreeTypeFontGenerator. (file-handle/coerce file-handle)))

(defn font-parameter []
  (FreeTypeFontGenerator$FreeTypeFontParameter.))

(defn set-size!
  [^FreeTypeFontGenerator$FreeTypeFontParameter parameter size]
  (set! (.size parameter) size))

(defn k->texture-filter 
  ^Texture$TextureFilter 
  [k]
  (case k
    :texture.filter/linear Texture$TextureFilter/Linear))

(defn set-min-filter!
  [^FreeTypeFontGenerator$FreeTypeFontParameter parameter filter]
  (set! (.minFilter parameter) (k->texture-filter filter)))

(defn set-mag-filter!
  [^FreeTypeFontGenerator$FreeTypeFontParameter parameter filter]
  (set! (.magFilter parameter) (k->texture-filter filter)))

(defn as-font-parameter ^FreeTypeFontGenerator$FreeTypeFontParameter [x]
  x)

(defn generate-font
  [generator parameter]
  (FreeTypeFontGenerator/.generateFont generator (as-font-parameter parameter)))

(defn orthographic-camera []
  (OrthographicCamera.))

(defn set-to-ortho!
  [^OrthographicCamera camera y-down? viewport-width viewport-height]
  (.setToOrtho camera y-down? (float viewport-width) (float viewport-height)))

(defn zoom
  [^OrthographicCamera camera]
  (.zoom camera))

(defn set-zoom!
  [^OrthographicCamera camera zoom]
  (set! (.zoom camera) zoom))

(defn viewport-width [^OrthographicCamera camera]
  (.viewportWidth camera))

(defn viewport-height [^OrthographicCamera camera]
  (.viewportHeight camera))

(defn up [^OrthographicCamera camera]
  (.up camera))

(defn position [^OrthographicCamera camera]
  (.position camera))

(defn combined [^OrthographicCamera camera]
  (.combined camera))

(defn frustum [^OrthographicCamera camera]
  (.frustum camera))

(defn update!
  [^OrthographicCamera camera]
  (.update camera))

(defn world-width [^Viewport viewport]
  (.getWorldWidth viewport))

(defn world-height [^Viewport viewport]
  (.getWorldHeight viewport))

(defn vp-camera [^Viewport viewport]
  (.getCamera viewport))

(defn unproject! [^Viewport viewport v2]
  (.unproject viewport (vector2/coerce v2)))

(defn vp-update! [^Viewport viewport width height center-camera?]
  (.update viewport width height center-camera?))
