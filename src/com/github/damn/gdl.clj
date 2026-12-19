(ns com.github.damn.gdl
  (:import (com.badlogic.gdx ApplicationListener Audio Files Gdx)
           (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application Lwjgl3ApplicationConfiguration)
           (com.badlogic.gdx.files FileHandle)
           (com.badlogic.gdx.graphics Camera Color Colors OrthographicCamera Pixmap Pixmap$Format Texture Texture$TextureFilter)
           (com.badlogic.gdx.graphics.g2d Batch BitmapFont BitmapFont$BitmapFontData SpriteBatch TextureRegion)
           (com.badlogic.gdx.graphics.g2d.freetype FreeTypeFontGenerator FreeTypeFontGenerator$FreeTypeFontParameter)
           (com.badlogic.gdx.math Matrix4)
           (com.badlogic.gdx.scenes.scene2d Actor EventListener Group Stage Touchable)
           (com.badlogic.gdx.scenes.scene2d.ui Button ButtonGroup ScrollPane Skin Table)
           (com.badlogic.gdx.scenes.scene2d.utils ChangeListener)
           (com.badlogic.gdx.utils.viewport FitViewport Viewport)
           (com.badlogic.gdx.utils Align Disposable ScreenUtils))
  (:refer-clojure :exclude [name])
  (:require [gdl.table :as table]
            [gdl.vector2 :as vector2]))

(defn ->Color
  [r g b a]
  (Color. (float r) (float g) (float b) (float a)))

(defn as-color
  ^Color [x]
  x)

(defn colors!
  [^String name color]
  (Colors/put name (as-color color)))

(def white Color/WHITE)

(defn float-bits
  ([^Color color]
   (.toFloatBits color))
  ([r g b a]
   (Color/toFloatBits (float r) (float g) (float b) (float a))))

(defn as-file-handle ^FileHandle [x]
  x)

(defn texture [file-handle]
  (Texture. (as-file-handle file-handle)))

(defn as-pixmap ^Pixmap [x]
  x)

(defn pm-set-color!
  [^Pixmap pixmap r g b a]
  (.setColor pixmap (float r) (float g) (float b) (float a)))

(defn draw-pixel!
  [^Pixmap pixmap x y]
  (.drawPixel pixmap (int x) (int y)))

(defn k->pixel-format
  ^Pixmap$Format
  [k]
  (case k
    :pixmap.format/rgba8888 Pixmap$Format/RGBA8888))

(defn pixmap
  ([file-handle]
   (Pixmap. (as-file-handle file-handle)))
  ([width height pixmap-format]
   (Pixmap. (int width) (int height) (k->pixel-format pixmap-format))))

(defn from-pixmap [pixmap]
  (Texture. (as-pixmap pixmap)))

(defn as-texture ^Texture [x]
  x)

(defn as-region ^TextureRegion [x]
  x)

(defn texture-region
  ([texture]
   (TextureRegion. (as-texture texture)))
  ([texture x y w h]
   (TextureRegion. (as-texture texture) (int x) (int y) (int w) (int h))))

(defn get-texture [^TextureRegion texture-region]
  (.getTexture texture-region))

(defn region-width
  [^TextureRegion texture-region]
  (.getRegionWidth texture-region))

(defn region-height
  [^TextureRegion texture-region]
  (.getRegionHeight texture-region))

(defn u [^TextureRegion texture-region]
  (.getU texture-region))

(defn v [^TextureRegion texture-region]
  (.getV texture-region))

(defn u2 [^TextureRegion texture-region]
  (.getU2 texture-region))

(defn v2 [^TextureRegion texture-region]
  (.getV2 texture-region))

(defn skin
  [file-handle]
  (Skin. (as-file-handle file-handle)))

(defn get-font [^Skin skin name]
  (.getFont skin name))

(defn as-skin ^Skin [x]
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

(defn as-event-listener ^EventListener [x]
  x)

(defprotocol PButtonGroup
  (bg-add! [button-group button])
  (bg-remove! [button-group button])
  (bg-checked [button-group]))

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

(defprotocol AddActor
  (add-actor! [_ actor]))

(defprotocol PGroup
  (find-actor [_ actor-name])
  (children [_])
  (clear-children! [_]))

(extend-type Group
  AddActor
  (add-actor! [group actor]
    (.addActor group (actor-coerce actor)))
  PGroup
  (find-actor [group actor-name]
    (.findActor group actor-name))
  (children [group]
    (.getChildren group))
  (clear-children! [group]
    (.clearChildren group)))

(defn scroll-pane [actor skin]
  (ScrollPane. (actor-coerce actor) (as-skin skin)))

(defn batch-coerce ^Batch [x]
  x)

(defn as-viewport ^Viewport [x]
  x)

(defn stage
  [viewport batch]
  (Stage. (as-viewport viewport) 
          (batch-coerce batch)))

; for those too if find-actor or viewport update
; coerces its first param even to a viewport or a group
; than those functions could be composed together like that.
(defn get-viewport [stage] (Stage/.getViewport stage))
(defn get-root [stage] (Stage/.getRoot stage))

(defn stage-hit [stage x y]
  (Stage/.hit stage (float x) (float y) true))

(defn act! [stage]
  (Stage/.act stage))

(defn stage-draw! [stage]
  (Stage/.draw stage))

(extend-type Stage
  AddActor
  (add-actor! [stage actor]
    (.addActor stage (actor-coerce actor))))

(defn table []
  (Table.))

(defn add-cell! [table actor]
  (Table/.add table (actor-coerce actor)))

(extend-type Table
  table/Table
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

(defn k->align 
  ^Align
  [k]
  (case k
    :align/center Align/center))

(defn k->touchable
  ^Touchable 
  [k]
  (case k 
    :touchable/disabled Touchable/disabled))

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
    (.addListener actor (as-event-listener listener)))
  (remove! [actor]
    (.remove actor))
  (set-touchable!
    [actor touchable]
    (.setTouchable actor (k->touchable touchable)))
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

(defprotocol PAudio
  (new-sound [_ file-handle]))

(extend-type Audio
  PAudio
  (new-sound [audio file-handle]
    (.newSound audio (as-file-handle file-handle))))

(defn as-matrix4 ^Matrix4 [x]
  x)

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
    (.setProjectionMatrix batch (as-matrix4 matrix)))
  (draw
    ([batch texture verts offset count]
     (.draw batch (as-texture texture) ^floats verts (int offset) (int count)))
    ([batch texture-region x y w h]
     (.draw batch (as-region texture-region) (float x) (float y) (float w) (float h)))
    ([batch texture-region x y origin-x origin-y w h scale-x scale-y rotation]
     (.draw batch
            (as-region texture-region)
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
  PButtonGroup
  (bg-add! [button-group button]
    (.add button-group (coerce-button button)))
  (bg-remove! [button-group button]
    (.remove button-group (coerce-button button)))
  (bg-checked [button-group]
    (.getChecked button-group)))

(defn button?* [x]
  (instance? Button x))

(defn free-type-font-generator [file-handle]
  (FreeTypeFontGenerator. (as-file-handle file-handle)))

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

(defn change-listener [changed!]
  (proxy [ChangeListener] []
    (changed [event actor]
      (changed! event actor))))

(defmacro with-drawing [batch & body]
  `(do
     (begin ~batch)
     ~@body
     (end ~batch)))

(defn draw-text-demo! []
  (let [viewport-width 1440
        viewport-height 900
        state (atom nil)]
    (application 
      {:create! (fn []
                  (let [batch (sprite-batch)
                        font (let [generator (free-type-font-generator (internal (files) "fonts/films.EXL_____.ttf"))
                                   parameter (doto (font-parameter)
                                               (set-size! 16)
                                               (set-min-filter! :texture.filter/linear)
                                               (set-mag-filter! :texture.filter/linear))
                                   font (generate-font generator parameter)]
                               (dispose! generator)
                               (set-markup-enabled! (data font) true)
                               font)
                        viewport (viewport viewport-width
                                               viewport-height
                                               (doto (orthographic-camera)
                                                 (set-to-ortho! false viewport-width viewport-height)))]
                    (reset! state 
                            {:batch batch
                             :font font
                             :viewport viewport})))
       :dispose! (fn []
                   (let [{:keys [batch font]} @state]
                     (dispose! batch)
                     (dispose! font)))
       :render! (fn []
                  (clear! 0.08 0.08 0.1 1)
                  (let [{:keys [batch viewport font]} @state]
                    (set-projection-matrix! batch (combined (vp-camera viewport)))
                    (with-drawing batch
                      (draw! font
                                 batch 
                                 "[RED]red[] [GREEN]green[] [GOLD]gold[]\nNEWLINW\nFOOZBAZ.!"
                                 220
                                 240
                                 0
                                 :align/center
                                 false))))
       :resize! (fn [width height]
                  (vp-update! (:viewport @state) width height true))
       :pause! (fn [])
       :resume! (fn [])
       :title "draw-text! demo"
       :width 1440
       :height 900
       :fps 60})))
