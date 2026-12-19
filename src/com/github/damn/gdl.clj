(ns com.github.damn.gdl
  (:import (clojure RayCaster)
           (com.badlogic.gdx ApplicationListener Audio Files Gdx Graphics Input Input$Keys Input$Buttons)
           (com.badlogic.gdx.audio Sound)
           (com.badlogic.gdx.backends.lwjgl3 Lwjgl3Application Lwjgl3ApplicationConfiguration)
           (com.badlogic.gdx.files FileHandle)
           (com.badlogic.gdx.graphics Camera Color Colors OrthographicCamera Pixmap Pixmap$Format Texture Texture$TextureFilter)
           (com.badlogic.gdx.graphics.g2d Batch BitmapFont BitmapFont$BitmapFontData SpriteBatch TextureRegion)
           (com.badlogic.gdx.graphics.g2d.freetype FreeTypeFontGenerator FreeTypeFontGenerator$FreeTypeFontParameter)
           (com.badlogic.gdx.math Frustum Intersector Circle Rectangle Matrix4 Vector3 Vector2)
           (com.badlogic.gdx.maps MapProperties MapLayer MapLayers)
           (com.badlogic.gdx.maps.tiled TiledMap TiledMapTile TiledMapTileLayer TiledMapTileLayer$Cell TmxMapLoader)
           (com.badlogic.gdx.maps.tiled.tiles StaticTiledMapTile)
           (com.badlogic.gdx.scenes.scene2d Actor Event EventListener Group Stage Touchable)
           (com.badlogic.gdx.scenes.scene2d.ui Button ButtonGroup ScrollPane Skin Table Cell CheckBox HorizontalGroup Image ImageButton Label SelectBox Stack TextButton TextField TextTooltip TooltipManager Tree Tree$Node Widget Window)
           (com.badlogic.gdx.scenes.scene2d.utils ClickListener Drawable Layout TextureRegionDrawable ChangeListener)
           (com.badlogic.gdx.utils.viewport FitViewport Viewport)
           (com.badlogic.gdx.utils Align Disposable ScreenUtils)
           (java.util Random)
           (space.earlygrey.shapedrawer ShapeDrawer))
  (:require [clj-commons.pretty.repl :as pretty-repl]
            [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.math :as math]
            [clojure.pprint :as pprint]
            [clojure.set :as set]
            [clojure.string :as str]
            [malli.core :as m]
            [malli.error :as me]
            [reduce-fsm :as fsm]))

(defn generate-vimrc-syntax-keywords [namesyms]
  (str 
    "let g:clojure_syntax_keywords = {" 
    "\n"

    "\\ 'clojureFunc':"  
    "\n"

    "\\ ["
    "\n"

    (apply str (interpose "\n" 
                          (map (fn [namesym]
                                 (str "\\ \"" (str namesym) "\",")) namesyms)))


    "\n"
    "\\ ]"

    "\n"
    "\\ }"))

(comment

  (spit "rslt" (generate-vimrc-syntax-keywords '(bloodcaves1 create-skill-icon fullscreen-supported?)))

  (= (generate-vimrc-syntax-keywords '(bloodcaves1 create-skill-icon fullscreen-supported?))
     "\\ 'clojureFunc': [\"bloodcaves1\", \"create-skill-icon\", \"fullscreen-supported?\"]")

  (count (keys (ns-interns *ns*)))
  ; 1253 too many it doesnt work lets split

  (let [ns-syms (take 10 (keys (ns-interns *ns*)))]
    (println "Found " (count ns-syms) "ns-syms.")
    (spit "rslt" (generate-vimrc-syntax-keywords ns-syms)))

  (let [ns-syms (keys (ns-interns *ns*))]
    (println "Found " (count ns-syms) "ns-syms.")
    (spit "rslt" (generate-vimrc-syntax-keywords ns-syms)))

  )

(defn ->Color
  ^Color 
  [[r g b a]]
  (Color. r g b a))

(defn colors!
  [^String name color]
  (Colors/put name (->Color color)))

(def white [1 1 1 1])

(defn float-bits 
  ^Float 
  [[r g b a]]
  (Color/toFloatBits (float r) (float g) (float b) (float a)))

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

(defn ->Skin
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

(defn ->Table []
  (Table.))

(defn add-cell! [table actor]
  (Table/.add table (actor-coerce actor)))

(defn row! [table]
  (Table/.row table))

(defn cell-defaults [table]
  (.defaults ^Table table))

(defn set-fill-parent! [table flag?]
  (Table/.setFillParent table flag?))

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

(defn as-vector2 ^Vector2 [x]
  x)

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
  (set-name! [actor name]
    (.setName actor name))
  (parent [actor]
    (.getParent actor))
  (stage->local-coordinates [actor v2]
    (.stageToLocalCoordinates actor (as-vector2 v2)))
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

(defn fit-viewport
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
  (.unproject viewport (as-vector2 v2)))

(defn vp-update! [^Viewport viewport width height center-camera?]
  (.update viewport width height center-camera?))

(defn change-listener [changed!]
  (proxy [ChangeListener] []
    (changed [event actor]
      (changed! event actor))))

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
                        viewport (fit-viewport viewport-width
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
                    (begin batch)
                    (draw! font
                           batch 
                           "[RED]red[] [GREEN]green[] [GOLD]gold[]\nNEWLINW\nFOOZBAZ.!"
                           220
                           240
                           0
                           :align/center
                           false)
                    (end batch)))
       :resize! (fn [width height]
                  (vp-update! (:viewport @state) width height true))
       :pause! (fn [])
       :resume! (fn [])
       :title "draw-text! demo"
       :width 1440
       :height 900
       :fps 60})))

(def buttons-left Input$Buttons/LEFT)

(defn pack!
  [^Layout layout]
  (.pack layout))

(defn bottom!
  "Adds bottom and clears top for the alignment of the actor within the cell."
  [^Cell cell]
  (.bottom cell))

(defn right!
  "Adds right and clears left for the alignment of the actor within the cell."
  [^Cell cell]
  (.right cell))

(defn left!
  "Adds left and clears right for the alignment of the actor within the cell."
  [^Cell cell]
  (.left cell))

(defn center!
  "Sets the alignment of the actor within the cell to [clojure.com.badlogic.gdx.utils.align/center]. This clears any other alignment."
  [^Cell cell]
  (.center cell))

(defn expand!
  "Sets expandX and expandY to 1."
  [^Cell cell]
  (.expand cell))

(defn expand-x!
  "Sets expandX to 1."
  [^Cell cell]
  (.expandX cell))

(defn expand-y!
  "Sets expandY to 1."
  [^Cell cell]
  (.expandY cell))

(defn fill-x!
  "Sets fillX to 1."
  [^Cell cell]
  (.fillX cell))

(defn fill-y!
  "Sets fillY to 1."
  [^Cell cell]
  (.fillY cell))

(defn colspan! [^Cell cell n]
  (.colspan cell (int n)))

(defn pad!
  "Sets the padTop, padLeft, padBottom, and padRight to the specified value."
  [^Cell cell fv]
  (.pad cell (float fv)))

(defn pad-top! [^Cell cell fv]
  (.padTop cell (float fv)))

(defn pad-bottom! [^Cell cell fv]
  (.padBottom cell (float fv)))

(defn width!
  "Sets the minWidth, prefWidth, and maxWidth to the specified value."
  [^Cell cell fv]
  (.width cell (float fv)))

(defn height!
  "Sets the minHeight, prefHeight, and maxHeight to the specified value."
  [^Cell cell fv]
  (.height cell (float fv)))

(def keys-a Input$Keys/A)
(def keys-d Input$Keys/D)
(def keys-e Input$Keys/E)
(def keys-enter Input$Keys/ENTER)
(def keys-equals Input$Keys/EQUALS)
(def keys-escape Input$Keys/ESCAPE)
(def keys-i Input$Keys/I)
(def keys-left Input$Keys/LEFT)
(def keys-minus Input$Keys/MINUS)
(def keys-p Input$Keys/P)
(def keys-right Input$Keys/RIGHT)
(def keys-s Input$Keys/S)
(def keys-space Input$Keys/SPACE)
(def keys-u Input$Keys/U)
(def keys-up Input$Keys/UP)
(def keys-down Input$Keys/DOWN)
(def keys-w Input$Keys/W)

(defn play!
  [^Sound sound]
  (.play sound))

(defn event-get-stage
  [^Event event]
  (.getStage event))

(defn set-text!
  [^Label label ^String text]
  (.setText label text))

(defn- set-label-text-actor [label-widget text-fn]
  (actor
    {:act!
     (fn [this _delta]
       (when (get-stage this)
         (set-text! label-widget (text-fn))))
     :draw!
     (fn [_this _batch _parent-alpha])}))

(defn ->Label [^String text skin]
  (Label. text (as-skin skin)))

(defn create-from-texture
  [texture]
  (Image. (as-texture texture)))

(defn as-drawable ^Drawable [x]
  x)

(defn create-from-drawable
  [drawable]
  (Image. (as-drawable drawable)))

(defn create-from-texture-region
  [texture-region]
  (Image. (as-region texture-region)))

(defn- add-upd-label!
  ([skin tbl text-fn icon]
   (let [lbl (->Label "" skin)
         sub-table (->Table)]
     (doseq [c [{:actor (create-from-texture icon)}
                {:actor lbl}]]
       (add-cell! sub-table (:actor c)))
     (row! sub-table)
     (pack! sub-table)
     (add-actor! tbl (set-label-text-actor lbl text-fn))
     (doto (add-cell! tbl sub-table)
       (right!)
       (expand-x!))))
  ([skin tbl text-fn]
   (let [lbl (->Label "" skin)]
     (add-actor! tbl (set-label-text-actor lbl text-fn))
     (doto (add-cell! tbl lbl)
       (right!)
       (expand-x!)))))

(defn ->Window [^String title skin]
  (Window. title (as-skin skin)))

(defn title-table [^Window window]
  (.getTitleTable window))

(defn ->TextButton [^String text skin]
  (TextButton. text (as-skin skin)))

(defn- main-table [skin menus update-labels]
  (let [table (->Table)]
    (doseq [cell (for [{:keys [label items]} menus]
                   {:actor
                    (doto (->TextButton label skin)
                      (add-listener! (change-listener
                                       (fn [event actor]
                                         (let [stage (event-get-stage event)]
                                           (add-actor! stage
                                                      (let [window (->Window label skin)]
                                                        (doseq [{:keys [label on-click]} items]
                                                          (add-cell! window (doto (->TextButton label skin)
                                                                         (add-listener! (change-listener
                                                                                          (fn [_event _actor]
                                                                                            (on-click)))))))
                                                        (row! window)
                                                        (pack! window)
                                                        (add-cell! (title-table window)
                                                              (doto (->TextButton "X" skin)
                                                                (add-listener! (change-listener
                                                                                 (fn [_event _actor]
                                                                                   (remove! window))))))
                                                        window)))))))})]
      (add-cell! table (:actor cell)))
    (row! table)
    (pack! table)
    (doseq [{:keys [label update-fn icon]} update-labels]
      (let [update-fn #(str label ": " (update-fn))]
        (if icon
          (add-upd-label! skin table update-fn icon)
          (add-upd-label! skin table update-fn))))
    table))

(defn frames-per-second
  [^Graphics graphics]
  (.getFramesPerSecond graphics))

(defn new-cursor
  [^Graphics graphics pixmap hotspot-x hotspot-y]
  (.newCursor graphics pixmap hotspot-x hotspot-y))

(defn set-input-processor!
  [^Input input processor]
  (.setInputProcessor input processor))

(defn get-input-position []
  [(Input/.getX (input))
   (Input/.getY (input))])

(defn set-cursor!
  [^Graphics graphics cursor]
  (.setCursor graphics cursor))

(defn get-delta-time [graphics]
  (Graphics/.getDeltaTime graphics))

(defn key-just-pressed?
  [^Input input key]
  (.isKeyJustPressed input key))

(defn key-pressed?
  [^Input input key]
  (.isKeyPressed input key))

(defn button-just-pressed?
  [^Input input button]
  (.isButtonJustPressed input (int button)))

(defn- sort-ops [ops]
  (sort-by (fn [[k]]
             (case k
               :op/inc 0
               :op/mult 1))
           ops))

(defn- apply-ops [ops base-value]
  (reduce (fn [base-value [k value]]
            (case k
              :op/inc  (+ base-value value)
              :op/mult (* base-value (inc (/ value 100)))))
          base-value
          (sort-ops ops)))

(defn mods-get-value [base-value modifiers modifier-k]
  {:pre [(= "modifier" (namespace modifier-k))]}
  (apply-ops (modifier-k modifiers)
             base-value))

(defn mods-format-text
  [mods]
  (when (seq mods)
    (str/join "\n"
              (keep (fn [[k modifier-ops]]
                      (str/join "\n"
                                (keep (fn [[op-k v]]
                                        (when-not (zero? v)
                                          (str (case (math/signum v)
                                                 0.0 ""
                                                 1.0 "+"
                                                 -1.0 "")
                                               (case op-k
                                                 :op/inc  (str v)
                                                 :op/mult (str v "%"))
                                               " "
                                               (str/capitalize (name k)))))
                                      (sort-ops modifier-ops))))
                    mods))))

(def val-max-schema
  (m/schema
   [:and
    [:vector {:min 2 :max 2} [:int {:min 0}]]
    [:fn {:error/fn (fn [{[^int v ^int mx] :value} _]
                      (when (< mx v)
                        (format "Expected max (%d) to be smaller than val (%d)" v mx)))}
     (fn [[^int a ^int b]] (<= a b))]]))

(defn- valid-val-max? [val-max]
  (m/validate val-max-schema val-max))

(defn to-pos-int [val-max]
  (mapv #(-> % int (max 0)) val-max))

(defn val-max-ratio
  "If mx and v is 0, returns 0, otherwise (/ v mx)"
  [[^int v ^int mx]]
  {:pre [(valid-val-max? [v mx])]}
  (if (and (zero? v) (zero? mx))
    0
    (/ v mx)))

(defn apply-min [val-max modifiers modifier-k]
  (assert (valid-val-max? val-max) val-max)
  (let [val-max (update val-max 0 mods-get-value modifiers modifier-k)
        [v mx] (to-pos-int val-max)
        result [v (max v mx)]]
    (assert (valid-val-max? result) result)
    result))

(defn apply-max [val-max modifiers modifier-k]
  (assert (valid-val-max? val-max) val-max)
  (let [val-max (update val-max 1 mods-get-value modifiers modifier-k)
        [v mx] (to-pos-int val-max)
        result [(min v mx) mx]]
    (assert (valid-val-max? result) result)
    result))

(defn get-hitpoints
  [{:keys [stats/hp
           stats/modifiers]}]
  (apply-max hp modifiers :modifier/hp-max))

(defn get-mana
  [{:keys [stats/mana
           stats/modifiers]}]
  (apply-max mana modifiers :modifier/mana-max))

(defn get-value
  [stats stat-k]
  (when-let [base-value (stat-k stats)]
    (mods-get-value base-value
                 (:stats/modifiers stats)
                 (keyword "modifier" (name stat-k)))))

(defn- add-ops [ops other-ops]
  (merge-with + ops other-ops))

(defn mods-add [mods other-mods]
  (merge-with add-ops mods other-mods))

(defn add-mods [stats mods]
  (update stats :stats/modifiers mods-add mods))

(defn- remove-ops [ops other-ops]
  (merge-with - ops other-ops))

(defn mods-remove [mods other-mods]
  (merge-with remove-ops mods other-mods))

#_(:require [clojure.test :refer :all])

#_(deftest add-and-remove
  (is (= (mods/add {:modifier/x {:+ 6}}
                   {:modifier/x {:* -5 :+ -1}})
         {:modifier/x {:+ 5, :* -5}}))

  (is (= (mods/remove {:modifier/x {:+ 6 :* -50}}
                      {:modifier/x {:+ 2 :* -50}})
         {:modifier/x {:+ 4, :* 0}})))

#_(deftest apply-test
  (is (= (mods/get-value 10
                         {:modifier/x {:op/inc 6
                                       :op/mult 50}}
                         :modifier/x)
         24))

  (is (= (mods/get-value 10
                         {:modifier/x {:op/inc -5
                                       :op/mult 20}}
                         :modifier/x)
         6)))

(defn remove-mods [stats mods]
  (update stats :stats/modifiers mods-remove mods))

(defn calc-damage
  ([source target damage]
   (update (calc-damage source damage)
           :damage/min-max
           apply-max
           (:stats/modifiers target)
           :modifier/damage-receive-max))
  ([source damage]
   (update damage
           :damage/min-max
           #(-> %
                (apply-min (:stats/modifiers source) :modifier/damage-deal-min)
                (apply-max (:stats/modifiers source) :modifier/damage-deal-max)))))

(defn effective-armor-save [source-stats target-stats]
  (max (- (or (get-value source-stats :stats/armor-save) 0)
          (or (get-value target-stats :stats/armor-pierce) 0))
       0))

(comment

  ; TODO first of all can I have tests next to the function (or inside the function?)
  ; then that test.check? or what jan used at stylefruits?
  ; then I have to define what is stuff
  ; that means i want pre post conditions and state space validation
  ; that means i must make a simpler game first

  (stats/effective-armor-save {} {:stats/modifiers {:modifiers/armor-save {:op/inc 10}}
                                  :stats/armor-save 0})
  ; broken
  (let [source* {:stats/armor-pierce 0.4}
        target* {:stats/armor-save   0.5}]
    (stats/effective-armor-save source* target*))
  )

(defn melee-damage [{:keys [entity/stats]}]
  (let [strength (or (get-value stats :stats/strength) 0)]
    {:damage/min-max [strength strength]}))

(defn stats-format-text
  [stats]
  (str/join "\n" (concat
                   ["*STATS*"
                    (str "Mana: " (get-mana stats))
                    (str "Hitpoints: " (get-hitpoints stats))]
                   (for [stat-k [:stats/movement-speed
                                 :stats/aggro-range
                                 :stats/reaction-time
                                 :stats/strength
                                 :stats/cast-speed
                                 :stats/attack-speed
                                 :stats/armor-save
                                 :stats/armor-pierce]]
                     (str (str/capitalize (name stat-k)) ": "
                          (get-value stats stat-k))))))

(defn pget
  [^MapProperties map-properties k]
  (.get map-properties k))

(defprotocol GetProperties
  (get-properties [_]))

(extend-type TiledMap
  GetProperties
  (get-properties
    [tiled-map]
    (.getProperties tiled-map)))

(extend-type TiledMapTileLayer
  GetProperties
  (get-properties
    [tiled-map-tile-layer]
    (.getProperties tiled-map-tile-layer)))

(defn get-cell
  [^TiledMapTileLayer layer x y]
  (.getCell layer (int x) (int y)))

(defprotocol GetName
  (get-name [_]))

(extend-type Actor
  GetName
  (get-name [this]
    (.getName this)))

(extend-type TiledMapTileLayer
  GetName
  (get-name [this]
    (.getName this)))

(defn tile-movement-property
  [tiled-map layer [x y]]
  (let [position [x y]]
    (when-let [cell (get-cell layer (int x) (int y))]
      (let [value (pget (TiledMapTile/.getProperties (TiledMapTileLayer$Cell/.getTile cell)) "movement")]
        (assert value
                (str "Value for :movement at position "
                     position " / mapeditor inverted position: " [(position 0)
                                                                 (- (dec (pget (get-properties tiled-map) "height"))
                                                                    (position 1))]
                     " and layer " (get-name layer) " is undefined."))
        value))))

(defn get-layers
  [^TiledMap tiled-map]
  (.getLayers tiled-map))

(defn movement-property-layers [tiled-map]
  (->> (get-layers tiled-map)
       reverse
       (filter #(pget (get-properties %) "movement-properties"))))

(defn movement-properties [tiled-map position]
  (for [layer (movement-property-layers tiled-map)]
    [(get-name layer)
     (tile-movement-property tiled-map layer position)]))

(defn movement-property [tiled-map position]
  (or (->> tiled-map
           movement-property-layers
           (some #(tile-movement-property tiled-map % position)))
      "none"))

(defn prepare-creature-tiles [creature-properties image->texture-region]
  (for [{:keys [entity/animation
                creature/level
                property/id]} creature-properties
        :let [image (first (:animation/frames animation))
              texture-region (image->texture-region image)]]
    {:creature/level level
     :tile/id id
     :tile/texture-region texture-region}))

(defn tiled-map-tile-layer [width height tilewidth tileheight name visible?]
  (doto (TiledMapTileLayer. (int width) (int height) (int tilewidth) (int tileheight))
    (.setName name)
    (.setVisible visible?)))

(defn as-tiled-map-tile ^TiledMapTile [x]
  x)

(defn set-cell! [layer x y tile]
  (TiledMapTileLayer/.setCell layer
                              (int x)
                              (int y)
                              ; (tiled-map-tile-layer-cell/coerce cell)
                              (doto (TiledMapTileLayer$Cell.)
                                (.setTile (as-tiled-map-tile tile)))))

(defn put! [^MapProperties map-properties k v]
  (.put map-properties k v))

(defn static-tiled-map-tile
  [texture-region]
  (StaticTiledMapTile. (as-region texture-region)))

(defn create-static-tiled-map-tile
  [{:keys [tile/id
           tile/texture-region]}]
  (assert (and id
               texture-region))
  (let [tile (static-tiled-map-tile texture-region)]
    (put! (TiledMapTile/.getProperties tile) "id" id)
    tile))

(defn as-map-layer ^MapLayer [x]
  x)

(defn add!
  [^MapLayers map-layers layer]
  (.add map-layers (as-map-layer layer)))

(defn add-creatures-layer! [tiled-map spawn-positions]
  (let [creature-tile (memoize create-static-tiled-map-tile)
        props (get-properties tiled-map)
        layer (tiled-map-tile-layer (pget props "width")
                                    (pget props "height")
                                    (pget props "tilewidth")
                                    (pget props "tileheight")
                                    "creatures"
                                    false)]
    (doseq [[[x y] tile] (for [[position creature-property] spawn-positions]
                           [position (creature-tile creature-property)])
            :when tile]
      (set-cell! layer x y tile))
    (add! (get-layers tiled-map) layer)))

(defn- draw-tile!
  [x
   y
   ^TiledMapTile tile
   unit-scale
   color-setter
   batch-color
   verts
   batch
   num-vertices]
  (let [region (.getTextureRegion tile)
        x1 (+ x (* (.getOffsetX tile) unit-scale))
        y1 (+ y (* (.getOffsetY tile) unit-scale))
        x2 (+ x1 (* (region-width region) unit-scale))
        y2 (+ y1 (* (region-height region) unit-scale))
        u1 (u region)
        v1 (v2 region)
        u2 (u2 region)
        v2 (v region)
        color11 (float-bits (color-setter batch-color x1 y1))
        color12 (float-bits (color-setter batch-color x1 y2))
        color22 (float-bits (color-setter batch-color x2 y2))
        color21 (float-bits (color-setter batch-color x2 y1))]
    (aset-float verts X1 x1)
    (aset-float verts Y1 y1)
    (aset-float verts C1 color11)
    (aset-float verts U1 u1)
    (aset-float verts V1 v1)
    (aset-float verts X2 x1)
    (aset-float verts Y2 y2)
    (aset-float verts C2 color12)
    (aset-float verts U2 u1)
    (aset-float verts V2 v2)
    (aset-float verts X3 x2)
    (aset-float verts Y3 y2)
    (aset-float verts C3 color22)
    (aset-float verts U3 u2)
    (aset-float verts V3 v2)
    (aset-float verts X4 x2)
    (aset-float verts Y4 y1)
    (aset-float verts C4 color21)
    (aset-float verts U4 u2)
    (aset-float verts V4 v1)
    (draw batch
                (get-texture region)
                verts
                0
                num-vertices)))

(defn- draw-tile-layer!
  [^TiledMapTileLayer layer
   batch
   view-bounds
   color-setter
   world-unit-scale]
  (let [num-vertices 20
        vertices (float-array num-vertices)
        batch-color (color batch)
        layer-width (.getWidth layer)
        layer-height (.getHeight layer)
        layer-tile-width (* (.getTileWidth layer) world-unit-scale)
        layer-tile-height (* (.getTileHeight layer) world-unit-scale)
        layer-offset-x (* (.getRenderOffsetX layer) world-unit-scale)
        layer-offset-y (* (- (.getRenderOffsetY layer)) world-unit-scale)
        col1 (max 0
                  (int (/ (- (:x view-bounds) layer-offset-x)
                          layer-tile-width)))
        col2 (min layer-width
                  (int (/ (+ (:x view-bounds)
                             (:width view-bounds)
                             layer-tile-width
                             (- layer-offset-x))
                          layer-tile-width)))
        row1 (max 0
                  (int (/ (- (:y view-bounds) layer-offset-y)
                          layer-tile-height)))
        row2 (min layer-height
                  (int (/ (+ (:y view-bounds)
                             (:height view-bounds)
                             layer-tile-height
                             (- layer-offset-y))
                          layer-tile-height)))
        x-start (+ (* col1 layer-tile-width)
                   layer-offset-x)
        verts (aclone vertices)]
    (loop [row row2
           y (+ (* row2 layer-tile-height)
                layer-offset-y)]
      (when (>= row row1)
        (loop [col col1
               x x-start]
          (when (< col col2)
            (when-let [cell (get-cell layer col row)]
              (when-let [tile (TiledMapTileLayer$Cell/.getTile cell)]
                (draw-tile! x
                            y
                            tile
                            world-unit-scale
                            color-setter
                            batch-color
                            verts
                            batch
                            num-vertices)))
            (recur (inc col)
                   (+ x layer-tile-width))))
        (recur (dec row)
               (- y layer-tile-height))))))

(defn vec3-x [^Vector3 v]
  (.x v))

(defn vec3-y [^Vector3 v]
  (.y v))

(defn vec3-z [^Vector3 v]
  (.z v))

(defn camera-view-bounds [camera]
  (let [width  (* (viewport-width camera) (zoom camera))
        height (* (viewport-height camera) (zoom camera))
        up (up camera)
        w (+ (* width  (Math/abs (float (vec3-y up))))
             (* height (Math/abs (float (vec3-x up)))))
        h (+ (* height (Math/abs (float (vec3-y up))))
             (* width  (Math/abs (float (vec3-x up)))))
        pos (position camera)]
    {:x (- (vec3-x pos) (/ w 2))
     :y (- (vec3-y pos) (/ h 2))
     :width w
     :height h}))

(defn draw-tiled-map!
  [tiled-map batch view-bounds color-setter world-unit-scale]
  (doseq [layer (filter TiledMapTileLayer/.isVisible (get-layers tiled-map))]
    (draw-tile-layer! layer
                      batch
                      view-bounds
                      color-setter
                      world-unit-scale)))

(defn- recursively-search [handle extensions]
  (loop [[handle & remaining] (fh-list handle)
         result []]
    (cond (nil? handle)
          result

          (directory? handle)
          (recur (concat remaining (fh-list handle)) result)

          (extensions (fh-extension handle))
          (recur remaining (conj result (fh-path handle)))

          :else
          (recur remaining result))))

(defn create-textures
  [internal {:keys [folder extensions]}]
  (into {}
        (for [path (->> (recursively-search (internal folder) extensions)
                        (map #(str/replace-first % folder "")))]
          [path (texture (internal path))])))

(defn safe-get [m k]
  (assert (contains? m k) (str "Cannot find key " (pr-str k)))
  (get m k))
(defn get-texture-region
  [textures {:keys [image/file image/bounds]}]
  (assert file)
  (let [texture (safe-get textures file)]
    (if-let [[x y w h] bounds]
      (texture-region texture x y w h)
      (texture-region texture))))

(defn timer-increment [timer duration]
  (update timer :stop-time + duration))

(defn v2-scale [[x y] scalar]
  [(* x scalar)
   (* y scalar)])

(defn v2-dot
  [[this-x this-y]
   [x y]]
  (+ (* this-x x)
     (* this-y y)))

(defn v2-crs
  "Calculates the 2D cross product between this and the given vector"
  [[this-x this-y] [x y]]
  (- (* this-x y)
     (* this-y x)))

(defn v2-length [[x y]]
  (math/sqrt (+ (* x x)
                (* y y))))

(defn v2-normalise [[x y :as v]]
  (let [len (v2-length v)]
    (if (zero? len)
      v
      [(/ x len)
       (/ y len)])))

(defn v2-normal-vectors [[x y]]
  [[(- (float y))         x]
   [          y (- (float x))]])

(defn v2-direction [[sx sy] [tx ty]]
  (v2-normalise [(- (float tx) (float sx))
                 (- (float ty) (float sy))]))

(defn v2-distance
  [[x1 y1]
   [x2 y2]]
  (let [x-d (- x2 x1)
        y-d (- y2 y1)]
    (math/sqrt (+ (* x-d x-d)
                  (* y-d y-d)))))

(defn default-line-width [shape-drawer]
  (ShapeDrawer/.getDefaultLineWidth shape-drawer))

(defn set-default-line-width [shape-drawer width]
  (ShapeDrawer/.setDefaultLineWidth shape-drawer width))

(defn with-line-width [shape-drawer width f]
  (let [old-line-width (default-line-width shape-drawer)]
    (set-default-line-width shape-drawer (* width old-line-width))
    (f)
    (set-default-line-width shape-drawer old-line-width)))

(defn sd-set-color! [shape-drawer color]
  (ShapeDrawer/.setColor shape-drawer (float-bits color)))

(defn filled-rectangle! [shape-drawer x y w h color]
  (sd-set-color! shape-drawer color)
  (ShapeDrawer/.filledRectangle shape-drawer (float x) (float y) (float w) (float h)))

(defn rectangle! [shape-drawer x y w h color]
  (sd-set-color! shape-drawer color)
  (ShapeDrawer/.rectangle shape-drawer x y w h))

(defn line! [shape-drawer [sx sy] [ex ey] color]
  (sd-set-color! shape-drawer color)
  (ShapeDrawer/.line shape-drawer (float sx) (float sy) (float ex) (float ey)))

(defn circle! [shape-drawer [x y] radius color]
  (sd-set-color! shape-drawer color)
  (ShapeDrawer/.circle shape-drawer x y radius))

(defn ellipse! [shape-drawer [x y] radius-x radius-y color]
  (sd-set-color! shape-drawer color)
  (ShapeDrawer/.ellipse shape-drawer x y radius-x radius-y))

(defn filled-circle! [shape-drawer [x y] radius color]
  (sd-set-color! shape-drawer color)
  (ShapeDrawer/.filledCircle shape-drawer (float x) (float y) (float radius)))

(defn sector! [shape-drawer [center-x center-y] radius start-radians radians color]
  (sd-set-color! shape-drawer color)
  (ShapeDrawer/.sector shape-drawer center-x center-y radius start-radians radians))

(defn touched-tiles*
  "x is leftmost point and y bottom most point in the rectangle."
  [{:keys [x y width height]}]
  {:pre [x y width height]}
  (let [x       (float x)
        y       (float y)
        width   (float width)
        height  (float height)
        l (int x)
        b (int y)
        r (int (+ x width))
        t (int (+ y height))]
    (set
     (if (or (> width 1) (> height 1))
       (for [x (range l (inc r))
             y (range b (inc t))]
         [x y])
       [[l b] [l t] [r b] [r t]]))))

(defn raycaster-blocked?
  [[bool-arr
    int-width
    int-height]
   [start-x start-y]
   [target-x target-y]]
  (RayCaster/rayBlocked (double start-x)
                        (double start-y)
                        (double target-x)
                        (double target-y)
                        int-width
                        int-height
                        bool-arr))

(defn- nad-corner? [grid [fromx fromy] [tox toy]]
  (and
   (= :ground (get-in grid [tox toy])) ; also filters nil/out of map
   (= :wall (get-in grid [tox fromy]))
   (= :wall (get-in grid [fromx toy]))))

; could be made faster because accessing the same posis oftentimes at nad-corner? check
(let [diagonal-steps [[-1 -1] [-1 1] [1 -1] [1 1]]]
  (defn- get-nads [grid]
    (loop [checkposis (filter (fn [{y 1 :as posi}]
                                (and (even? y)
                                     (= :ground (get-in grid posi))))
                              (for [x (range (count grid))
                                    y (range (count (grid 0)))]
                                [x y]))
           result []]
      (if (seq checkposis)
        (let [position (first checkposis)
              diagonal-posis (map #(mapv + position %) diagonal-steps)
              nads (map (fn [nad] [position nad])
                        (filter #(nad-corner? grid position %) diagonal-posis))]
          (recur
           (rest checkposis)
           (doall (concat result nads)))) ; doall else stackoverflow error
        result))))

(comment
  (def found (atom false))

  (defn search-buggy-nads []
    (println "searching buggy nads")
    (doseq [n (range 100000)
            :when (not @found)]
      (println "try " n)
      (let [grid (cellular-automata-gridgen 100 80 :fillprob 62 :generations 0 :wall-borders true)
            nads (get-nads grid)
            fixed-grid (mark-nads grid nads :ground)]
        (when
          (and
            (not (zero? (count nads)))
            (not (zero? (count (get-nads fixed-grid)))))
          (println "found!")
          (reset! found [grid fixed-grid]))))
    (println "found buggy nads? " @found))

  )

(defn- get-tiles-needing-fix-for-nad [grid [[fromx fromy] [tox toy]]]
  (let [xstep (- tox fromx)
        ystep (- toy fromy)
        cell1x (+ fromx xstep)
        cell1y fromy
        cell1 [cell1x cell1y]
        cell11 [(+ cell1x xstep) (+ cell1y (- ystep))]
        cell2x (+ cell1x xstep)
        cell2y cell1y
        cell2 [cell2x cell2y]
        cell21 [(+ cell2x xstep) (+ cell2y ystep)]
        cell3 [cell2x (+ cell2y ystep)]]
    ;    (println "from: " [fromx fromy] " to: " [tox toy])
    ;    (println "xstep " xstep " ystep " ystep)
    ;    (println "cell1 " cell1)
    ;    (println "cell11 " cell11)
    ;    (println "cell2 " cell2)
    ;    (println "cell21 " cell21)
    ;    (println "cell3 " cell3)
    (if-not (nad-corner? grid cell1 cell11)
      [cell1]
      (if-not (nad-corner? grid cell2 cell21)
        [cell1 cell2]
        [cell1 cell2 cell3]))))

(defn fix-nads [grid]
  {:pre [(= #{:wall :ground} (set (apply concat grid)))]
   :post [(= #{:wall :ground} (set (apply concat %)))]}
  (reduce #(assoc-in %1 %2 :ground) grid
          (mapcat #(get-tiles-needing-fix-for-nad grid %)
                  (get-nads grid))))

(let [offsets [[-1 -1] [-1 0] [-1 1] [0 -1] [0 1] [1 -1] [1 0] [1 1]]]
  (defn get-8-neighbours [position]
    (mapv #(mapv + position %) offsets)))
(defn flood-fill [grid start walk-on-position?]
  (loop [next-positions [start]
         filled []
         grid grid]
    (if (seq next-positions)
      (recur (filter #(and (get-in grid %)
                           (walk-on-position? %))
                     (distinct
                      (mapcat get-8-neighbours
                              next-positions)))
             (concat filled next-positions)
             (reduce #(assoc-in %1 %2 nil) grid next-positions))
      filled)))

(defn- recur-sort [m]
  (into (sorted-map)
        (zipmap (keys m)
                (map #(if (map? %)
                        (recur-sort %)
                        %)
                     (vals m)))))

(defn save! [db file]
  (let [data (->> (vals db)
                  (sort-by #(keyword "properties" (namespace (:property/id %))))
                  (map recur-sort)
                  doall)]
    (.start
     (Thread.
      (fn []
        (binding [*print-level* nil]
          (->> data
               pprint/pprint
               with-out-str
               (spit file))))))))

(defn all-raw [db property-type]
  (->> (vals db)
       (filter #(= property-type (keyword "properties" (namespace (:property/id %)))))))

(defn ->Vector2
  [x y]
  (Vector2. x y))

(defn v2-x [v2]
  (.x ^Vector2 v2))

(defn v2-y [v2]
  (.y ^Vector2 v2))

(defn unproject [vp [x y]]
  (let [v2 (->Vector2 x y)]
    (unproject! vp v2)
    [(v2-x v2) (v2-y v2)]))

(defn ->Widget [{:keys [draw!]}]
  (proxy [Widget] []
    (draw [batch parent-alpha]
      (draw! this batch parent-alpha))))

(defn inventory-window-cell-highlight-widget [cell draw-cell-rect!]
  (->Widget
    {:draw!
     (fn [this _batch _parent-alpha]
       (let [stage-mouse-coords (unproject (get-viewport (get-stage this)) (get-input-position))
             local (let [v2 (stage->local-coordinates this (->Vector2 (stage-mouse-coords 0) (stage-mouse-coords 1)))]
                     [(v2-x v2) (v2-y v2)])]
         (draw-cell-rect! (get-x this)
                          (get-y this)
                          (hit this (local 0) (local 1) true)
                          cell)))}))

(defn inventory-window-cell-image-widget [background-drawable cell-size]
  (doto (create-from-drawable background-drawable)
    (set-name! "image-widget")
    (set-user-object! {:background-drawable background-drawable
                       :cell-size cell-size})))

(defn add-actors! [g actors]
  (run! #(add-actor! g %) actors))

(defn ->Stack []
  (Stack.))

(defn click-listener [clicked!]
  (proxy [ClickListener] []
    (clicked [event x y]
      (clicked! event x y))))

(defn- inv-window-cell [actors name cell on-click-cell]
  (doto (->Stack)
    (add-actors! actors)
    (add-listener! (click-listener
                           (fn [event _x _y]
                             (on-click-cell event cell))))
    (set-name! name)
    (set-user-object! cell)))

(defn toggle-visible! [obj]
  (set-visible! obj (not (visible? obj))))

(defn- build-inventory-cell-table [rows name]
  (let [cell-table (->Table)]
    (doseq [row rows]
      (doseq [actor row]
        (add-cell! cell-table actor))
      (row! cell-table))
    (pack! cell-table)
    (set-name! cell-table name)
    cell-table))

(defn- build-inventory-window
  [cell-table
   {:keys [skin position title pad name visible?]}]
  (let [window (->Window title skin)]
    (doto (add-cell! window cell-table)
      (pad! pad))
    (row! window)
    (pack! window)
    (set-name! window name)
    (set-visible! window visible?)
    (let [[x y] position]
      (set-position! window x y))
    window))

(defn create-content-grid [width height cell-size]
  (let [w (inc (int (/ width cell-size)))
        h (inc (int (/ height cell-size)))
        xyfn (fn [idx]
               (atom {:idx idx
                      :entities #{}}))]
    {:grid (mapv (fn [x] (mapv (fn [y] (xyfn [x y]))
                               (range h)))
                 (range w))
     :cell-w cell-size
     :cell-h cell-size}))

(defn update-entity!
  [{:keys [grid
           cell-w
           cell-h]}
   eid]
  (let [{:keys [entity/position]
         content-cell :moon.content-grid/content-cell} @eid
        [x y] position
        new-cell (get-in grid [(int (/ x cell-w))
                               (int (/ y cell-h))])]
    (when-not (= content-cell new-cell)
      (swap! new-cell update :entities conj eid)
      (swap! eid assoc :moon.content-grid/content-cell new-cell)
      (when content-cell
        (swap! content-cell update :entities disj eid)))))

(defn remove-entity! [_ eid]
  (-> @eid
      :moon.content-grid/content-cell
      (swap! update :entities disj eid)))

(defn active-entities*
  [{:keys [grid]} center-entity]
  (assert (map? center-entity))
  (->> (let [idx (-> center-entity
                     :moon.content-grid/content-cell
                     deref
                     :idx)]
         (cons idx (get-8-neighbours idx)))
       (keep #(get-in grid %))
       (mapcat (comp :entities deref))))

(defn- sshuffle
  "Return a random permutation of coll"
  [coll random]
  (let [al (java.util.ArrayList. ^java.util.Collection coll)]
    (java.util.Collections/shuffle al ^java.util.Random random)
    (clojure.lang.RT/vector (.toArray al))))

(defn- from-mapgrid
  "Transforms a grid of {position value} to a grid2d.
  Returns [grid convert-fn]: convert-fn converts a position of the old grid to a position of the new one."
  [grid calc-newgrid-value]
  (let [posis (keys grid)
        xs (map #(% 0) posis)
        min-x (apply min xs)
        max-x (apply max xs)
        ys (map #(% 1) posis)
        min-y (apply min ys)
        max-y (apply max ys)
        width (inc (- max-x min-x))
        height (inc (- max-y min-y))
        convert (fn [[x y]] [(- x min-x -1)
                             (- y min-y -1)])
        w (+ width 2)
        h (+ height 2)
        xyfn (fn [[x y]]
               ; new grid starts 1 left/top of leftest cell
               (calc-newgrid-value (get grid [(+ x min-x -1)
                                              (+ y min-y -1)])))]
    ; +2 so there are walls on all borders around the farthest ground cells
    [(mapv (fn [x] (mapv (fn [y] (xyfn [x y]))
                         (range h)))
           (range w))
     convert]))

(defn next-float [random]
  (Random/.nextFloat random))

(defn get-4-neighbours [[x y]]
  [[(inc x) y]
   [(dec x) y]
   [x (inc y)]
   [x (dec y)]])
;  Cave Algorithmus.
;  http://properundead.com/2009/03/cave-generator.html
;  http://properundead.com/2009/07/procedural-generation-3-cave-source.html
;  http://forums.tigsource.com/index.php?topic=5174.0
; gute ergebnisse: :wide / 500-4000 max-cells / turn-ratio 0.5
; besser 150x150 anstatt 100x100 w h
; TODO glaubich einziger unterschied noch: openpaths wird bei jeder cell neu berechnet?
; TODO max-tries wenn er nie über min-cells kommt? -> im let dazu definieren vlt max 30 sekunden -> in tries umgerechnet??
(defn generate-caves [random min-cells max-cells get-adj-num-fn]
  (let [create-order (fn [] (sshuffle (range 4) random))
        turn-ratio 0.25
        start [0 0]
        start-grid (assoc {} start :ground) ; grid of posis to :ground or no entry for walls
        finished (fn [grid end cell-cnt]
                   ;(println "Reached cells: " cell-cnt) ; TODO cell-cnt stimmt net genau
                   ; TODO already called there down ... make mincells check there
                   (if (< cell-cnt min-cells)
                     (generate-caves random min-cells max-cells get-adj-num-fn) ; recur?
                     (let [[grid convert] (from-mapgrid grid #(if (nil? %) :wall :ground))]
                       {:grid  grid
                        :start (convert start)
                        :end   (convert end)})))]
    (loop [posi-seq [start]
           grid     start-grid
           cell-cnt 0
           current-order (create-order)]
      ; TODO min cells check !?
      (if (>= cell-cnt max-cells)
        (finished grid
                  (last posi-seq)
                  cell-cnt)
        (let [current-order (if (< (next-float random) turn-ratio)
                              (create-order)
                              current-order)
              neighbours (get-4-neighbours (last posi-seq))
              try-carve-posis (take (get-adj-num-fn (count posi-seq) random)
                                    (map #(get neighbours %) current-order))
              carve-posis (filter #(nil? (get grid %)) try-carve-posis)
              new-pos-seq (concat (drop-last posi-seq) carve-posis)]
          (if (not-empty new-pos-seq)
            (recur new-pos-seq
                   (reduce #(assoc %1 %2 :ground) grid carve-posis)
                   (+ cell-cnt (count carve-posis))
                   current-order)
            ; TODO here min-cells check ?
            (finished grid (last posi-seq) cell-cnt)))))))

(def k->adj-num
  {:wide
   (fn [open-paths random]
     (if (= open-paths 1)
       (case (int (* 3 (next-float random)))
         0 1
         2)
       (case (int (* 4 (next-float random)))
         0 1
         1 2
         2 3
         3 4
         1)))
   :thin
   ; höhle mit breite 1 überall nur -> turn-ratio verringern besser
   (fn [open-paths random]
     (if (= open-paths 1)
       1
       (case (int (* 7 (next-float random)))
         0 0
         1 2
         1)))
   :default
   ; etwas breiter als 1 aber immernoch zu dünn für m ein game -> turn-ratio verringern besser
   (fn [open-paths random]
     (if (= open-paths 1)
       (case (int (* 4 (next-float random)))
         0 1
         1 1
         2 1
         3 2
         1)
       (case (int (* 4 (next-float random)))
         0 0
         1 1
         2 1
         3 2
         1)))})
(defn create-caves [random min-cells max-cells adjnum-type]
  (generate-caves random min-cells max-cells (k->adj-num adjnum-type)))

(defn- module-index->tiled-map-positions
  [[module-x module-y]
   [modules-width modules-height]
   module-offset-tiles]
  (let [start-x (* module-x (+ modules-width module-offset-tiles))
        start-y (* module-y (+ modules-height module-offset-tiles))]
    (for [x (range start-x (+ start-x modules-width))
          y (range start-y (+ start-y modules-height))]
      [x y])))

(def transition-idxvalues [2 8 1 4])

(defn- transition-idx-value [position position->transition?]
  (->> position
       get-4-neighbours
       (map-indexed (fn [idx position]
                      (if (position->transition? position)
                        (transition-idxvalues idx)
                        0)))
       (apply +)))

(defn- place-module*
  [module-offset-tiles
   modules-scale
   scaled-grid
   unscaled-position
   & {:keys [transition?
             transition-neighbor?]}]
  (let [floor-modules-row-width 4
        floor-modules-row-height 4
        floor->module-index (fn []
                              [(rand-int floor-modules-row-width)
                               (rand-int floor-modules-row-height)])
        transition-modules-row-width 4
        transition-modules-row-height 4
        transition-modules-offset-x 4
        transition-idxvalue->module-index (fn [idxvalue]
                                            [(+ (rem idxvalue transition-modules-row-width)
                                                transition-modules-offset-x)
                                             (int (/ idxvalue transition-modules-row-height))])
        [modules-width modules-height] modules-scale
        floor-idxvalue 0
        idxvalue (if transition?
                   (transition-idx-value unscaled-position transition-neighbor?)
                   floor-idxvalue)
        tiled-map-positions (module-index->tiled-map-positions
                             (if transition?
                               (transition-idxvalue->module-index idxvalue)
                               (floor->module-index))
                             modules-scale
                             module-offset-tiles)
        offsets (for [x (range modules-width)
                      y (range modules-height)]
                  [x y])
        offset->tiled-map-position (zipmap offsets tiled-map-positions)
        scaled-position (mapv * unscaled-position modules-scale)]
    (reduce (fn [grid offset]
              (assoc-in grid
                     (mapv + scaled-position offset)
                     (offset->tiled-map-position offset)))
            scaled-grid
            offsets)))

(defn- place-step
  [modules-tiled-map
   modules-scale
   scaled-grid
   unscaled-grid
   unscaled-floor-positions
   unscaled-transition-positions]
  (let [module-offset-tiles 1
        number-modules-x 8
        number-modules-y 4
        [modules-width modules-height] modules-scale
        props (get-properties modules-tiled-map)
        _ (assert (and (= (pget props "width")
                          (* number-modules-x (+ modules-width module-offset-tiles)))
                       (= (pget props "height")
                          (* number-modules-y (+ modules-height module-offset-tiles)))))
        scaled-grid (reduce (fn [scaled-grid unscaled-position]
                              (place-module* module-offset-tiles
                                             modules-scale
                                             scaled-grid
                                             unscaled-position
                                             :transition? false))
                            scaled-grid
                            unscaled-floor-positions)
        scaled-grid (reduce (fn [scaled-grid unscaled-position]
                              (place-module* module-offset-tiles
                                             modules-scale
                                             scaled-grid
                                             unscaled-position
                                             :transition? true
                                             :transition-neighbor? #(#{:transition :wall}
                                                                     (get-in unscaled-grid %))))
                            scaled-grid
                            unscaled-transition-positions)]
    scaled-grid))

(defn get-keys
  [map-properties]
  (MapProperties/.getKeys map-properties))

(defn get-values
  [map-properties]
  (MapProperties/.getValues map-properties))

(defn copy-tile
  [^StaticTiledMapTile tile]
  (StaticTiledMapTile. tile))

(defn- grid->tiled-map
  [schema-tiled-map grid]
  (let [copy-tile (memoize copy-tile)]
    {:properties (merge (let [props (get-properties schema-tiled-map)]
                          (zipmap (get-keys props)
                                  (get-values props)))
                        {"width" (count grid)
                         "height" (count (grid 0))})
     :layers (for [layer (get-layers schema-tiled-map)]
               {:name (get-name layer)
                :visible? (TiledMapTileLayer/.isVisible layer)
                :properties (let [props (get-properties layer)]
                              (zipmap (get-keys props)
                                      (get-values props)))
                :tiles (for [x (range (count grid))
                             y (range (count (grid 0)))
                             :let [position [x y]
                                   local-position (get-in grid position)]
                             :when local-position]
                         (when (vector? local-position)
                           (when-let [cell (get-cell layer (local-position 0) (local-position 1))]
                             [position (copy-tile (TiledMapTileLayer$Cell/.getTile cell))])))})}))

(defn ->TiledMap []
  (TiledMap.))

(defn- create-tiled-map* [schema-tiled-map scaled-grid]
  (let [{:keys [properties layers]} (grid->tiled-map schema-tiled-map scaled-grid)
        tiled-map (->TiledMap)]
    (doseq [[k v] properties]
      (assert (string? k))
      (put! (get-properties tiled-map) k v))
    (doseq [{:keys [name visible? properties tiles]} layers]
      (assert (string? name))
      (assert (boolean? visible?))
      (let [props (get-properties tiled-map)
            layer (tiled-map-tile-layer (pget props "width")
                                        (pget props "height")
                                        (pget props "tilewidth")
                                        (pget props "tileheight")
                                        name
                                        visible?)]
        (doseq [[k v] properties]
          (assert (string? k))
          (put! (get-properties layer) k v))
        (doseq [[[x y] tile] tiles
                :when tile]
          (set-cell! layer x y tile))
        (add! (get-layers tiled-map) layer)))
    tiled-map))

(defn ->Random []
  (Random.))

(defn load-tmx-map [path]
  (.load (TmxMapLoader.) path))

(defn create-modules-level
  [{:keys [level/creature-properties
           world/map-size
           world/spawn-rate]
    :or {map-size 5
         spawn-rate 0.05}}]
  (let [scale [32 20]
        {:keys [start grid]} (create-caves (->Random) map-size map-size :wide)
        grid (fix-nads grid)
        grid (let [grid (reduce #(assoc-in %1 %2 :transition)
                                grid
                                (filter (fn [position]
                                          (and (= :wall (get-in grid position))
                                               (some #(= :ground (get-in grid %))
                                                     (get-8-neighbours position))))
                                        (for [x (range (count grid)) y (range (count (grid 0)))] [x y])))]
               (assert (or
                        (= #{:wall :ground :transition} (set (apply concat grid)))
                        (= #{:ground :transition} (set (apply concat grid))))
                       (str "(set (apply concat grid)): " (set (apply concat grid))))
               grid)
        scaled-grid (let [[sw sh] scale
                          w (* (count grid) sw)
                          h (* (count (grid 0)) sh)
                          xyfn (fn [[x y]]
                                 (get-in grid
                                         [(int (/ x sw))
                                          (int (/ y sh))]))]
                      (mapv (fn [x] (mapv (fn [y] (xyfn [x y]))
                                          (range h)))
                            (range w)))
        schema-tiled-map (load-tmx-map "maps/modules.tmx")
        scaled-grid (place-step schema-tiled-map
                                scale
                                scaled-grid
                                grid
                                (filter #(= :ground (get-in grid %)) (for [x (range (count grid)) y (range (count (grid 0)))] [x y]))
                                (filter #(= :transition (get-in grid %)) (for [x (range (count grid)) y (range (count (grid 0)))] [x y])))
        tiled-map (create-tiled-map* schema-tiled-map scaled-grid)
        start-position (mapv * start scale)
        can-spawn? #(= "all" (movement-property tiled-map %))
        _ (assert (can-spawn? start-position))
        spawn-positions (flood-fill scaled-grid start-position can-spawn?)
        creatures (for [position spawn-positions
                        :when (and (not= position start-position)
                                   (<= (rand) spawn-rate)
                                   (seq creature-properties))]
                    [position (rand-nth creature-properties)])]
    (add-creatures-layer! tiled-map creatures)
    {:tiled-map tiled-map
     :start-position start-position}))

(defn- scale-grid [grid start scale]
  (let [w (* (count grid) scale)
        h (* (count (grid 0)) scale)
        xyfn (fn [posi]
               (get-in grid (mapv #(int (/ % scale)) posi)))
        grid (mapv (fn [x] (mapv (fn [y] (xyfn [x y]))
                                 (range h)))
                   (range w))]
    {:start-position (mapv #(* % scale) start)
     :grid grid}))

(defn- get-rand-weighted-item
  "given a sequence of items and their weight, returns a weighted random item.
  for example {:a 5 :b 1} returns b only in about 1 of 6 cases"
  [weights]
  (let [result (rand-int (reduce + (map #(% 1) weights)))]
    (loop [r 0
           items weights]
      (let [[item weight] (first items)
            r (+ r weight)]
        (if (> r result)
          item
          (recur (int r) (rest items)))))))

(defn- position-tile-fn [grid]
  (let [uf-grounds (for [x [1 5]
                         y (range 5 11)
                         :when (not= [x y] [5 5])]
                     [x y])
        uf-walls (for [x [1]
                       y [13,16,19,22,25,28]]
                   [x y])
        transition? (fn [[x y]]
                      (= :ground (get-in grid [x (dec y)])))
        rand-0-3 (fn [] (get-rand-weighted-item {0 60 1 1 2 1 3 1}))
        rand-0-5 (fn [] (get-rand-weighted-item {0 30 1 1 2 1 3 1 4 1 5 1}))
        [ground-x ground-y] (rand-nth uf-grounds)
        {wall-x 0 wall-y 1} (rand-nth uf-walls)
        [transition-x transition-y] [wall-x (inc wall-y)]
        wall-tile (fn []
                    {:sprite-idx [(+ wall-x (rand-0-5)) wall-y]
                     :movement "none"})
        transition-tile (fn []
                          {:sprite-idx [(+ transition-x (rand-0-5))
                                        transition-y]
                           :movement "none"})
        ground-tile (fn []
                      {:sprite-idx [(+ ground-x (rand-0-3))
                                    ground-y]
                       :movement "all"})]
    (fn [position]
      (case (get-in grid position)
        :wall (wall-tile)
        :transition (if (transition? position)
                      (transition-tile)
                      (wall-tile))
        :ground (ground-tile)))))

(defn- create-tiled-map [grid tile-size create-tile position->tile]
  (let [properties {"width" (count grid)
                    "height" (count (grid 0))
                    "tilewidth" tile-size
                    "tileheight" tile-size}
        layers [{:name "ground"
                 :visible? true
                 :properties {"movement-properties" true}
                 :tiles (for [x (range (count grid))
                              y (range (count (grid 0)))
                              :let [position [x y]]]
                          [position (create-tile (position->tile position))])}]
        tiled-map (->TiledMap)]
    (doseq [[k v] properties]
      (assert (string? k))
      (put! (get-properties tiled-map) k v))
    (doseq [{:keys [name visible? properties tiles]} layers]
      (assert (string? name))
      (assert (boolean? visible?))
      (let [props (get-properties tiled-map)
            layer (tiled-map-tile-layer (pget props "width")
                                        (pget props "height")
                                        (pget props "tilewidth")
                                        (pget props "tileheight")
                                        name
                                        visible?)]
        (doseq [[k v] properties]
          (assert (string? k))
          (put! (get-properties layer) k v))
        (doseq [[[x y] tile] tiles
                :when tile]
          (set-cell! layer x y tile))
        (add! (get-layers tiled-map) layer)))
    tiled-map))

(defn create-uf-caves
  [world-fn-ctx]
  (let [{:keys [level/creature-properties
                textures
                tile-size
                texture-path
                spawn-rate
                scaling
                cave-size
                cave-style]}
        (merge {:tile-size 48
                :texture-path "images/uf_terrain.png"
                :spawn-rate 0.02
                :scaling 3
                :cave-size 200
                :cave-style :wide}
               world-fn-ctx)
        {:keys [start grid]} (create-caves (->Random) cave-size cave-size cave-style)
        _ (assert (= #{:wall :ground} (set (apply concat grid))))
        grid (fix-nads grid)
        create-tile (let [texture (get textures texture-path)]
                      (memoize
                       (fn [& {:keys [sprite-idx movement]}]
                         {:pre [#{"all" "air" "none"} movement]}
                         (let [texture-region (texture-region texture
                                                                     (* (sprite-idx 0) tile-size)
                                                                     (* (sprite-idx 1) tile-size)
                                                                     tile-size
                                                                     tile-size)
                               tile (static-tiled-map-tile texture-region)]
                           (put! (TiledMapTile/.getProperties tile) "movement" movement)
                           tile))))
        _ (assert (= #{:wall :ground} (set (apply concat grid))))
        {:keys [start-position grid]} (scale-grid grid start scaling)
        grid (let [grid (reduce #(assoc-in %1 %2 :transition) grid
                                (filter (fn [position]
                                          (and (= :wall (get-in grid position))
                                               (some #(= :ground (get-in grid %))
                                                     (get-8-neighbours position))))
                                        (for [x (range (count grid)) y (range (count (grid 0)))] [x y])))]
               (assert (or
                        (= #{:wall :ground :transition} (set (apply concat grid)))
                        (= #{:ground :transition} (set (apply concat grid))))
                       (str "(set (apply concat grid)): " (set (apply concat grid))))
               grid)
        position->tile (position-tile-fn grid)
        tiled-map (create-tiled-map grid tile-size create-tile position->tile)
        can-spawn? #(= "all" (movement-property tiled-map %))
        _ (assert (can-spawn? start-position))
        level (inc (rand-int 6))
        creatures (filter #(= level (:creature/level %)) creature-properties)
        spawn-positions (flood-fill grid start-position can-spawn?)
        creatures (for [position spawn-positions
                        :when (and (not= position start-position)
                                   (<= (rand) spawn-rate))]
                    [position (rand-nth creatures)])]
    (add-creatures-layer! tiled-map creatures)
    {:tiled-map tiled-map
     :start-position start-position}))

(def slots #{:inventory.slot/bag
             :inventory.slot/weapon
             :inventory.slot/shield
             :inventory.slot/helm
             :inventory.slot/chest
             :inventory.slot/leg
             :inventory.slot/glove
             :inventory.slot/boot
             :inventory.slot/cloak
             :inventory.slot/necklace
             :inventory.slot/rings})

(defn- known-slot? [slot]
  (slots slot))

(defn- cells-and-items [inventory slot]
  (assert (known-slot? slot) (str "Slot :" (pr-str slot)))
  (let [grid (slot inventory)]
    (for [x (range (count grid))
          y (range (count (grid 0)))
          :let [position [x y]]]
      [[slot position] (get-in grid position)])))

(defn- free-cell [inventory slot]
  (assert (known-slot? slot) (str "Slot :" (pr-str slot)))
  (first (filter (fn [[_cell cell-item]]
                   (nil? cell-item))
                 (cells-and-items inventory slot))))

(defn valid-item? [item]
  (let [keyset (set (keys item))]
    (or (= #{:property/id
             :property/pretty-name
             :entity/image
             :item/slot
             :stats/modifiers} keyset)
        (= #{:property/id
             :property/pretty-name
             :entity/image
             :item/slot} keyset))))

(defn can-pickup-item? [inventory item]
  (assert (valid-item? item))
  (or (free-cell inventory (:item/slot item))
      (free-cell inventory :inventory.slot/bag)))

(defn item-at [inventory [slot position]]
  (get-in (slot inventory) position))

(defn valid-slot? [[slot _] item]
  (or (= :inventory.slot/bag slot)
      (= (:item/slot item) slot)))

(defn applies-modifiers? [[slot _]]
  (not= :inventory.slot/bag slot))

(defn enemy [faction]
  (case faction
    :evil :good
    :good :evil))

(defn timer-stopped? [{:keys [stop-time]} elapsed-time]
  (>= elapsed-time stop-time))

(defn timer-ratio* [{:keys [duration stop-time] :as timer} elapsed-time]
  {:post [(<= 0 % 1)]}
  (if (timer-stopped? timer elapsed-time)
    0
    ; min 1 because floating point math inaccuracies
    (min 1 (/ (- stop-time elapsed-time) duration))))

(defn- remove-newlines [s]
  (let [new-s (-> s
                  (str/replace "\n\n" "\n")
                  (str/replace #"^\n" "")
                  str/trim-newline)]
    (if (= (count new-s) (count s))
      s
      (remove-newlines new-s))))

(defn- inv-get-cell [inventory-window cell]
  (->> (children (find-actor inventory-window "inventory-cell-table"))
       (filter #(= (user-object %) cell))
       first))

(defn texture-region-drawable [texture-region]
  (TextureRegionDrawable. (as-region texture-region)))

(defn tint!
  [^TextureRegionDrawable drawable color]
  (.tint drawable (->Color color)))

(defn set-min-size! [^TextureRegionDrawable drawable width height]
  (.setMinSize drawable width height))

(defn text-tooltip [^String text skin]
  (TextTooltip. text (as-skin skin)))

(defn set-drawable!
  [^Image image drawable]
  (.setDrawable image (as-drawable drawable)))

(defn set-item!* [inventory-window cell {:keys [texture-region tooltip-text]} skin]
  (let [cell-widget (inv-get-cell inventory-window cell)
        image-widget (find-actor cell-widget "image-widget")
        cell-size (:cell-size (user-object image-widget))]
    (set-drawable! image-widget (doto (texture-region-drawable texture-region)
                                        (set-min-size! cell-size cell-size)))
    (add-listener! cell-widget (text-tooltip tooltip-text skin))
    nil))

(defn item-info-text [item]
  (assert (valid-item? item))
  (str/join "\n"
            (remove nil?
                    [(str "[PRETTY_NAME]" (:property/pretty-name item) "[]")
                     (str "[LIME]" (str/capitalize (name (:item/slot item))) "[]")
                     (when (seq (:stats/modifiers item))
                       (str "[CYAN]" (mods-format-text (:stats/modifiers item)) "[]"))])))

(defn image-button [drawable]
  (ImageButton. (as-drawable drawable)))

(defn add-skill!
  [action-bar
   {:keys [skill-id
           texture-region
           tooltip-text]}
   skin]
  (let [scale 2
        horizontal-group (find-actor action-bar "moon.ui.action-bar.horizontal-group")
        button-group (user-object horizontal-group)
        button (doto (image-button
                      (doto (texture-region-drawable texture-region)
                        (set-min-size! (* scale (region-width texture-region))
                                                               (* scale (region-height texture-region)))))
                 (add-listener! (text-tooltip tooltip-text skin))
                 (set-user-object! skill-id))]
    (add-actor! horizontal-group button)
    (bg-add! button-group button)
    nil))

#_(defn remove-skill!
  [action-bar skill-id]
  (let [horizontal-group (find-actor action-bar "moon.ui.action-bar.horizontal-group")
        button-group (user-object horizontal-group)
        button (get horizontal-group skill-id)]
    (remove! button)
    (bg-remove! button-group button)
    nil))

(defn inventory-window-remove-item!* [inventory-window cell]
  (let [cell-widget (inv-get-cell inventory-window cell)
        image-widget (find-actor cell-widget "image-widget")]
    (set-drawable! image-widget (:background-drawable (user-object image-widget)))
    ; !! TODO FIXME FIXME FIXME !!!
    ;(.removeListener actor (.getListeners actor))
    ; ... first find the listener
    #_(tooltip/remove! cell-widget)
    nil))

(defn toggle-inventory-visible!* [stage]
  (-> (get-root stage)
      (find-actor "moon.ui.windows.inventory")
      toggle-visible!))

(defn close-windows!* [stage]
  (->> (children (find-actor (get-root stage) "moon.ui.windows"))
       (run! #(set-visible! % false))))

(defn toggle-entity-info!* [stage]
  (-> (get-root stage)
      (find-actor "moon.ui.windows.entity-info")
      toggle-visible!))

(defn set-modal! [^Window window modal?]
  (.setModal window modal?))

(defn show-modal!* [skin stage {:keys [title text button-text on-click]}]
  (assert (not (find-actor (get-root stage) "moon.ui.modal-window")))
  (let [^String title title
        ^String text text
        window (->Window title skin)]
    (add-cell! window (->Label text skin))
    (row! window)
    (add-cell! window (doto (->TextButton button-text skin)
                   (add-listener! (change-listener
                                    (fn [_event _actor]
                                      (remove! (find-actor (get-root stage) "moon.ui.modal-window"))
                                      (on-click))))))
    (row! window)
    (pack! window)
    (set-modal! window true)
    (set-name! window "moon.ui.modal-window")
    (set-position! window
                  (/ (world-width (get-viewport stage)) 2)
                  (* (world-height (get-viewport stage)) (/ 3 4))
                  :align/center)
    (add-actor! stage window)))

(defn- create-info-window
  [{:keys [title
           actor-name
           visible?
           position
           set-label-text!
           skin]}]
  (let [skin skin
        label (->Label "MY LABEL TEXT" skin)
        window (->Window title skin)
        c (add-cell! window label)]
    (expand! c)
    (row! window)
    (pack! window)
    (set-name! window actor-name)
    (set-visible! window visible?)
    (let [[x y] position]
      (set-position! window x y))
    (add-actor! window (actor
                               {:act!
                                (fn [this _delta]
                                  (when (get-stage this)
                                    (set-text! label (set-label-text!)))
                                  (pack! window))
                                :draw!
                                (fn [_this _batch _parent-alpha])}))
    window))

(defn nearest-entity [cell faction]
  (-> cell faction :eid))

(defn nearest-entity-distance [cell faction]
  (-> cell faction :distance))

(defn cached-adjacent-cells [grid cell]
  (if-let [result (:adjacent-cells @cell)]
    result
    (let [result (into [] (keep #(get-in grid %)) (get-8-neighbours (:position @cell)))]
      (swap! cell assoc :adjacent-cells result)
      result)))

(defn nearest-enemy [grid entity]
  (nearest-entity @(get-in grid (mapv int (:entity/position entity)))
                  (enemy (:entity/faction entity))))

(defn nearest-enemy-distance [grid entity]
  (nearest-entity-distance @(get-in grid (mapv int (:entity/position entity)))
                           (enemy (:entity/faction entity))))

(defn add-text-effect [entity text duration timer-create]
  (assoc entity :entity/string-effect
         (if-let [existing (:entity/string-effect entity)]
           (-> existing
               (update :text str "\n" text)
               (update :counter timer-increment duration))
           {:text text
            :counter (timer-create duration)})))

(defn- inventory-cell-path [[slot [x y]]]
  [:entity/inventory slot x y])

(defn set-item [entity cell item]
  (assert (and (nil? (get-in entity (inventory-cell-path cell)))
               (valid-slot? cell item)))
  (cond-> (assoc-in entity (inventory-cell-path cell) item)
    (applies-modifiers? cell)
    (update :entity/stats add-mods (:stats/modifiers item))))

(defn remove-item [entity cell]
  (let [item (get-in entity (inventory-cell-path cell))]
    (assert item)
    (cond-> (assoc-in entity (inventory-cell-path cell) nil)
      (applies-modifiers? cell)
      (update :entity/stats remove-mods (:stats/modifiers item)))))

(defrecord GridCell 
  [position
   middle
   adjacent-cells
   movement
   entities
   occupied
   good
   evil])

(defn blocks-vision? [{:keys [movement]}]
  (= movement :none))

(defn cell-blocked? [{:keys [movement]} z-order]
  (case movement
    :none true
    :air (case z-order
           :z-order/flying false
           :z-order/ground true)
    :all false))

(defn pf-blocked? [cell]
  (cell-blocked? cell :z-order/ground))

(defn occupied-by-other? [{:keys [occupied]} eid]
  (some #(not= % eid) occupied))

(defn direction [entity other-entity]
  (v2-direction (:entity/position entity)
                (:entity/position other-entity)))

(defn start-point [entity target-entity]
  (mapv + (:entity/position entity)
        (v2-scale (direction entity target-entity)
                  (/ (:entity/width entity) 2))))

(defn end-point [entity target-entity maxrange]
  (mapv + (start-point entity target-entity)
        (v2-scale (direction entity target-entity)
                  maxrange)))

(defn in-range? [entity target-entity maxrange]
  (< (- (float (v2-distance (:entity/position entity)
                            (:entity/position target-entity)))
        (float (/ (:entity/width entity)  2))
        (float (/ (:entity/width target-entity) 2)))
     (float maxrange)))

(defn make-rectangle
  [x y width height]
  (Rectangle. (float x) (float y) (float width) (float height)))

(defn rectangle
  [{:keys [entity/position
           entity/width
           entity/height]}]
  (let [[x y] [(- (position 0) (/ width  2))
               (- (position 1) (/ height 2))]]
    (make-rectangle x y width height)))

(defn rect-overlaps?
  [^Rectangle a ^Rectangle b]
  (.overlaps a b))

(defn overlaps? [entity other-entity]
  (rect-overlaps? (rectangle entity)
                       (rectangle other-entity)))

(defn touched-tiles
  [{:keys [entity/position
           entity/width
           entity/height]}]
  (touched-tiles*
   {:x (- (position 0) (/ width  2))
    :y (- (position 1) (/ height 2))
    :width  width
    :height height}))

(let [order (get-8-neighbours [0 0])
      diagonal? (fn [[^int x ^int y]]
                  (and (not (zero? x))
                       (not (zero? y))))]
  (def ^:private diagonal-check-indizes
    (into {} (for [[x y] (filter diagonal? order)]
               [(.indexOf ^clojure.lang.PersistentVector order [x y])
                (vec (keep-indexed (fn [i p] (when (#{[x 0] [0 y]} p) i)) order))]))))

(defn- not-allowed-diagonal? [at-idx adjacent-cells]
  (when-let [[a b] (get diagonal-check-indizes at-idx)]
    (and (nil? (adjacent-cells a))
         (nil? (adjacent-cells b)))))

(defn- remove-not-allowed-diagonals [adjacent-cells]
  (remove nil?
          (map-indexed
           (fn [idx cell]
             (when-not (or (nil? cell)
                           (not-allowed-diagonal? idx adjacent-cells))
               cell))
           adjacent-cells)))

(defn- filter-viable-cells [eid adjacent-cells]
  (remove-not-allowed-diagonals
   (mapv #(when-not (or (pf-blocked? @%)
                        (occupied-by-other? @% eid))
            %)
         adjacent-cells)))

(defn- get-min-dist-cell [distance-to cells]
  (let [cells (filter distance-to cells)]
    (when (seq cells)
      (apply min-key distance-to cells))))

(defn- viable-cell? [grid distance-to own-dist eid cell]
  (when-let [best-cell (get-min-dist-cell
                        distance-to
                        (filter-viable-cells eid (cached-adjacent-cells grid cell)))]
    (when (< (float (distance-to best-cell)) (float own-dist))
      cell)))

(defn- find-next-cell
  "returns {:target-entity eid} or {:target-cell cell}. Cell can be nil."
  [grid eid own-cell]
  (let [faction (enemy (:entity/faction @eid))
        distance-to #(nearest-entity-distance @% faction)
        nearest-entity-at #(nearest-entity @% faction)
        own-dist (distance-to own-cell)
        adjacent-cells (cached-adjacent-cells grid own-cell)]
    (if (and own-dist (zero? (float own-dist)))
      {:target-entity (nearest-entity-at own-cell)}
      (if-let [adjacent-cell (first (filter #(and (distance-to %)
                                                  (zero? (float (distance-to %))))
                                            adjacent-cells))]
        {:target-entity (nearest-entity-at adjacent-cell)}
        {:target-cell (let [cells (filter-viable-cells eid adjacent-cells)
                            min-key-cell (get-min-dist-cell distance-to cells)]
                        (cond
                          (not min-key-cell) ; red
                          own-cell

                          (not own-dist)
                          min-key-cell

                          (> (float (distance-to min-key-cell)) (float own-dist)) ; red
                          own-cell

                          (< (float (distance-to min-key-cell)) (float own-dist)) ; green
                          min-key-cell

                          (= (distance-to min-key-cell) own-dist) ; yellow
                          (or
                           (some #(viable-cell? grid distance-to own-dist eid %) cells)
                           own-cell)))}))))

(defn- inside-cell? [grid entity cell]
  (let [cells (keep #(get-in grid %) (touched-tiles entity))]
    (and (= 1 (count cells))
         (= cell (first cells)))))

(defn find-direction [grid eid]
  (let [position (:entity/position @eid)
        own-cell (get-in grid (mapv int position))
        {:keys [target-entity target-cell]} (find-next-cell grid eid own-cell)]
    (cond
      target-entity
      (v2-direction position (:entity/position @target-entity))

      (nil? target-cell)
      nil

      :else
      (when-not (and (= target-cell own-cell)
                     (occupied-by-other? @own-cell eid))
        (when-not (inside-cell? grid @eid target-cell)
          (v2-direction position (:middle @target-cell)))))))

(comment
 (clear-marked-cells! :good (get @faction->marked-cells :good))

 (defn- faction->tiles->entities-map* [entities]
   (into {}
         (for [[faction entities] (->> entities
                                       (filter   #(:entity/faction @%))
                                       (group-by #(:entity/faction @%)))]
           [faction
            (zipmap (map #(mapv int (:entity/position @%)) entities)
                    entities)])))

 (def max-iterations 1)

 (let [entities (map ids->eids [140 110 91])
       tl->es (:good (faction->tiles->entities-map* entities))]
   tl->es
   (def last-marked-cells (generate-potential-field :good tl->es)))
 (println *1)
 (def marked *2)
 (step/f :good *1)
 )

(defn diagonal? [[x1 y1] [x2 y2]]
  (and (not= x1 x2)
       (not= y1 y2)))
(defn- potential-field-step [grid faction last-marked-cells]
  (let [marked-cells (transient [])
        distance #(nearest-entity-distance % faction)
        nearest-entity-at #(nearest-entity % faction)
        marked? faction]
    (doseq [cell (sort-by #(distance @%) last-marked-cells)
            adjacent-cell (cached-adjacent-cells grid cell)
            :let [cell* @cell
                  adjacent-cell* @adjacent-cell]
            :when (not (or (pf-blocked? adjacent-cell*)
                           (marked? adjacent-cell*)))
            :let [distance-value (+ (float (distance cell*))
                                    (float (if (diagonal? (:position cell*)
                                                          (:position adjacent-cell*))
                                             1.4 ; square root of 2 * 10
                                             1)))]]
      (swap! adjacent-cell assoc faction {:distance distance-value
                                          :eid (nearest-entity-at cell*)})
      (conj! marked-cells adjacent-cell))
    (persistent! marked-cells)))

(defn- generate-potential-field
  [grid faction tiles->entities max-iterations]
  (let [entity-cell-seq (for [[tile eid] tiles->entities]
                          [eid (get-in grid tile)])
        marked (map second entity-cell-seq)]
    (doseq [[eid cell] entity-cell-seq]
      (swap! cell assoc faction {:distance 0
                                 :eid eid}))
    (loop [marked-cells     marked
           new-marked-cells marked
           iterations 0]
      (if (= iterations max-iterations)
        marked-cells
        (let [new-marked (potential-field-step grid faction new-marked-cells)]
          (recur (concat marked-cells new-marked)
                 new-marked
                 (inc iterations)))))))

; Assumption: The map contains no not-allowed diagonal cells, diagonal wall cells where both
; adjacent cells are walls and blocked.
; (important for wavefront-expansion and field-following)
; * entities do not move to NADs (they remove them)
; * the potential field flows into diagonals, so they should be reachable too.
;
; TODO assert somewhere/at map load no NAD's and @ potential field init & remove from
; potential-field-following the removal of NAD's.

; TODO remove max pot field movement player screen + 10 tiles as of screen size
; => is coupled to max-steps & also
; to friendly units follow player distance

(defn pf-update!
  [grid pf-cache faction entities max-iterations]
  (let [tiles->entities (let [entities (filter #(= (:entity/faction @%) faction)
                                               entities)]
                          (zipmap (map #(mapv int (:entity/position @%)) entities)
                                  entities))
        last-state   [faction :tiles->entities]
        marked-cells [faction :marked-cells]]
    (when-not (= (get-in @pf-cache last-state) tiles->entities)
      (swap! pf-cache assoc-in last-state tiles->entities)
      (doseq [cell (get-in @pf-cache marked-cells)]
        (swap! cell dissoc faction))
      (swap! pf-cache assoc-in marked-cells (generate-potential-field
                                             grid
                                             faction
                                             tiles->entities
                                             max-iterations)))))

(defn valid-position? [grid {:keys [entity/z-order] :as body} entity-id]
  (assert (:entity/collides? body))
  (let [cells* (map deref (keep #(get-in grid %) (touched-tiles body)))]
    (and (not-any? #(cell-blocked? % z-order) cells*)
         (->> (into #{} (mapcat :entities) cells*)
              (not-any? (fn [other-entity]
                          (let [other-entity @other-entity]
                            (and (not= (:entity/id other-entity) entity-id)
                                 (:entity/collides? other-entity)
                                 (overlaps? other-entity
                                                 body)))))))))

(defn try-move [grid body entity-id movement]
  (let [{:keys [direction speed delta-time]} movement
        new-body (update body :entity/position
                         #(mapv (fn [p d] (+ p (* d speed delta-time))) % direction))]
    (when (valid-position? grid new-body entity-id)
      new-body)))

(defn try-move-solid-body [grid body entity-id {[vx vy] :direction :as movement}]
  (let [xdir (math/signum (float vx))
        ydir (math/signum (float vy))]
    (or (try-move grid body entity-id movement)
        (try-move grid body entity-id (assoc movement :direction [xdir 0]))
        (try-move grid body entity-id (assoc movement :direction [0 ydir])))))

(defn body->occupied-cells
  [grid {:keys [entity/position
                entity/width
                entity/height]
         :as body}]
  (if (or (> (float width) 1) (> (float height) 1))
    (keep #(get-in grid %) (touched-tiles body))
    [(get-in grid (mapv int position))]))

(defn set-occupied-cells! [grid eid]
  (let [cells (body->occupied-cells grid @eid)]
    (doseq [cell cells]
      (assert (not (get (:occupied @cell) eid)))
      (swap! cell update :occupied conj eid))
    (swap! eid assoc :entity/occupied-cells cells)))

(defn set-touched-cells! [grid eid]
  (let [cells (keep #(get-in grid %) (touched-tiles @eid))]
    (assert (not-any? nil? cells))
    (swap! eid assoc :entity/touched-cells cells)
    (doseq [cell cells]
      (assert (not (get (:entities @cell) eid)))
      (swap! cell update :entities conj eid))))

(defn remove-from-occupied-cells! [_ eid]
  (doseq [cell (:entity/occupied-cells @eid)]
    (assert (get (:occupied @cell) eid))
    (swap! cell update :occupied disj eid)))

(defn remove-from-touched-cells! [_ eid]
  (doseq [cell (:entity/touched-cells @eid)]
    (assert (get (:entities @cell) eid))
    (swap! cell update :entities disj eid)))

(defn rect-contains?
  [^Rectangle rectangle x y]
  (.contains rectangle (float x) (float y)))

(defn point->entities [grid pos]
  (when-let [cell (get-in grid (mapv int pos))]
    (filter #(rect-contains? (rectangle @%) (first pos) (second pos))
            (:entities @cell))))

(defn create-animation
  [{:keys [animation/frames
           animation/frame-duration
           animation/looping?
           delete-after-stopped?]}]
  (assert (not (and looping? delete-after-stopped?)))
  {:frames (vec frames)
   :frame-duration frame-duration
   :looping? looping?
   :cnt 0
   :maxcnt (* (count frames) (float frame-duration))
   :delete-after-stopped? delete-after-stopped?})

(defn- create-grid [tiled-map]
  (let [props (get-properties tiled-map)
        w (pget props "width")
        h (pget props "height")
        xyfn (fn [position]
               (atom
                (map->GridCell
                 {:position position
                  :middle (mapv (partial + 0.5) position)
                  :movement (case (movement-property tiled-map position)
                               "none" :none
                               "air" :air
                               "all" :all)
                  :entities #{}
                  :occupied #{}})))]
    (mapv (fn [x] (mapv (fn [y] (xyfn [x y]))
                        (range h)))
          (range w))))

(defn- create-raycaster [grid]
  (let [width (count grid)
        height (count (grid 0))
        arr (make-array Boolean/TYPE width height)]
    (doseq [cell (map deref (apply concat grid))]
      (let [[x y] (:position cell)]
        (aset arr x y (boolean (blocks-vision? cell)))))
    [arr width height]))

(defn- button?
  [actor]
  (or (button?* actor)
      (when-let [parent (parent actor)]
        (button?* parent))))

(defn label? [x]
  (instance? Label x))

(defn title-label [^Window window]
  (.getTitleLabel window))

(defn window? [x]
  (instance? Window x))

(defn mouseover-actor-info* [actor]
  (let [inventory-slot (and (parent actor)
                            (= "inventory-cell" (get-name (parent actor)))
                            (user-object (parent actor)))]
    (cond
      inventory-slot
      [:mouseover-actor/inventory-cell inventory-slot]

      (when (label? actor)
        (when-let [p (parent actor)]
          (when-let [p (parent p)]
            (and (window? p)
                 (= (title-label p) actor)))))
      [:mouseover-actor/window-title-bar]

      (button? actor)
      [:mouseover-actor/button]

      :else
      [:mouseover-actor/unspecified])))

(comment
  (def ^:private count-rays? false)

  (def ray-positions (atom []))
  (def do-once (atom true))

  (count @ray-positions)
  2256
  (count (distinct @ray-positions))
  608
  (* 608 4)
  2432
  )
(defn- tile-color-setter*
  [{:keys [ray-blocked?
           explored-tile-corners
           light-position
           see-all-tiles?
           explored-tile-color
           visible-tile-color
           invisible-tile-color]}]
  #_(reset! do-once false)
  (let [light-cache (atom {})]
    (fn tile-color-setter [_color x y]
      (let [position [(int x) (int y)]
            explored? (get-in @explored-tile-corners position) ; TODO needs int call ?
            base-color (if explored?
                         explored-tile-color
                         invisible-tile-color)
            cache-entry (get @light-cache position :not-found)
            blocked? (if (= cache-entry :not-found)
                       (let [blocked? (ray-blocked? light-position position)]
                         (swap! light-cache assoc position blocked?)
                         blocked?)
                       cache-entry)]
        #_(when @do-once
            (swap! ray-positions conj position))
        (if blocked?
          (if see-all-tiles?
            visible-tile-color
            base-color)
          (do (when-not explored?
                (swap! explored-tile-corners assoc-in (mapv int position) true))
              visible-tile-color))))))

(defn- white-pixel-texture []
  (let [pixmap (doto (pixmap 1 1 :pixmap.format/rgba8888)
                 (pm-set-color! 1 1 1 1)
                 (draw-pixel! 0 0))
        texture (from-pixmap pixmap)]
    (dispose! pixmap)
    texture))

(defn- draw-text!*
  [batch
   default-font
   unit-scale
   {:keys [font scale x y text up?]}]
  (let [font (or font default-font)
        scale (or scale 1)
        font-data (data font)
        old-scale (scale-x font-data)
        target-width 0
        wrap? false
        scale (* (float unit-scale)
                 (float scale))]
    (set-scale! font-data (* old-scale scale))
    (draw! font
               batch
               text
               (float x)
               (float (+ y (if up?
                             (-> text
                                 (str/split #"\n")
                                 count
                                 (* (line-height font)))
                             0)))
               (float target-width)
               :align/center
               wrap?)
    (set-scale! font-data old-scale)))

(defn- draw-texture-region! [batch unit-scale texture-region [x y] & {:keys [center? rotation]}]
  (let [[w h] (let [dimensions [(region-width texture-region)
                                (region-height texture-region)]]
                (if (= unit-scale 1)
                  dimensions
                  (mapv (comp float (partial * unit-scale))
                        dimensions)))]
    (if center?
      (draw batch
                  texture-region
                  (- (float x) (/ (float w) 2))
                  (- (float y) (/ (float h) 2))
                  (/ (float w) 2)
                  (/ (float h) 2)
                  w
                  h
                  1
                  1
                  (or rotation 0))
      (draw batch
                  texture-region
                  x
                  y
                  w
                  h))))

(defn- create-fsm
  [fsm initial-state]
  (assoc (fsm initial-state nil) :state initial-state))

(defn- empty-inventory []
  (->> #:inventory.slot{:bag      [6 4]
                        :weapon   [1 1]
                        :shield   [1 1]
                        :helm     [1 1]
                        :chest    [1 1]
                        :leg      [1 1]
                        :glove    [1 1]
                        :boot     [1 1]
                        :cloak    [1 1]
                        :necklace [1 1]
                        :rings    [2 1]}
       (map (fn [[slot [width height]]]
              [slot (mapv (fn [x] (mapv (fn [y] nil)
                                        (range height)))
                          (range width))]))
       (into {})))

(defn- skills->id-map [skills]
  (reduce (fn [m {:keys [property/id] :as skill}]
            (assert (not (contains? m id)))
            (assoc m id skill))
          {}
          skills))

(defn- place-items [entity items]
  (reduce (fn [entity item]
            (assert (valid-item? item))
            (let [[cell cell-item] (can-pickup-item? (:entity/inventory entity) item)]
              (assert cell)
              (assert (nil? cell-item))
              (set-item entity cell item)))
          entity
          items))

(defn- spawn-creature [{:keys [id position creature-property components]}]
  (assert creature-property)
  (let [entity (-> creature-property
                   (assoc :entity/id id
                          :entity/position position
                          :entity/collides? true
                          :entity/z-order (if (:entity/flying? creature-property)
                                            :z-order/flying
                                            :z-order/ground))
                   (assoc :entity/destroy-audiovisual :audiovisuals/creature-die)
                   (cond-> (:entity/stats creature-property)
                     (update :entity/stats (fn [stats]
                                             (-> stats
                                                 (update :stats/mana (fn [v] [v v]))
                                                 (update :stats/hp   (fn [v] [v v])))))
                     (:entity/animation creature-property)
                     (update :entity/animation create-animation)))
        {:keys [fsm initial-state]} (:entity/fsm components)
        components (assoc components
                          :entity/fsm (create-fsm fsm initial-state)
                          initial-state nil)]
    (assert (not-any? #(contains? entity %) (keys components)))
    (let [items (:entity/inventory entity)
          entity (cond-> (merge entity components)
                   (:entity/skills entity) (update :entity/skills skills->id-map))]
      (if items
        (-> entity
            (assoc :entity/inventory (empty-inventory))
            (place-items items))
        entity))))

(defn timer-create [duration elapsed-time]
  {:pre [(>= duration 0)]}
  {:duration duration
   :stop-time (+ elapsed-time duration)})

(defn- spawn-item [position item id]
  {:entity/id id
   :entity/position position
   :entity/width 0.75
   :entity/height 0.75
   :entity/z-order :z-order/on-ground
   :entity/image (:entity/image item)
   :entity/item item
   :entity/clickable {:type :clickable/item
                      :text (:property/pretty-name item)}})

(defn- spawn-line [{:keys [id start end duration color thick?]} create-timer]
  {:entity/id id
   :entity/position start
   :entity/width 0.5
   :entity/height 0.5
   :entity/z-order :z-order/effect
   :entity/line-render {:thick? thick? :end end :color color}
   :entity/delete-after-duration (create-timer duration)})

(defn- spawn-projectile
  [{:keys [id position direction faction]}
   {:keys [entity/image
           projectile/max-range
           projectile/speed
           entity-effects
           projectile/size
           projectile/piercing?]}
   create-timer]
  {:entity/id id
   :entity/position position
   :entity/width size
   :entity/height size
   :entity/z-order :z-order/flying
   :entity/rotation-angle (let [angle (math/to-degrees
                                       (math/atan2 (v2-crs [0 1] direction)
                                                   (v2-dot [0 1] direction)))]
                            (if (neg? angle)
                              (+ angle 360)
                              angle))
   #_(comment

     (clojure.pprint/pprint
       (for [v [[0 1]
                [1 1]
                [1 0]
                [1 -1]
                [0 -1]
                [-1 -1]
                [-1 0]
                [-1 1]]]
         [v
          (let [angle (clojure.math/to-degrees
                        (clojure.math/atan2 (v2/crs [0 1] v)
                                            (v2/dot [0 1] v)))]
            (if (neg? angle) (+ angle 360) angle))]))

     )
   :entity/image image
   :entity/faction faction
   :entity/delete-after-duration (create-timer (/ max-range speed))
   :entity/destroy-audiovisual :audiovisuals/hit-wall
   :entity/projectile-collision {:entity-effects entity-effects
                                 :piercing? piercing?
                                 :direction direction
                                 :speed speed
                                 :already-hit-bodies #{}}})

(defn create-skin! [file-handle]
  (let [s (->Skin file-handle)]
    (set-markup-enabled!
     (data (get-font s "default-font"))
     true)
    s))

(defn create-viewport! [width height world-unit-scale]
  (let [world-width (* width world-unit-scale)
        world-height (* height world-unit-scale)]
    (fit-viewport world-width
                         world-height
                         (doto (orthographic-camera)
                           (set-to-ortho! false world-width world-height)))))

(defn create-default-font! [{:keys [path size quality-scaling use-integer-positions?]}]
  (let [generator (free-type-font-generator (internal (files) path))
        parameter (doto (font-parameter)
                    (set-size! (* size quality-scaling))
                    (set-min-filter! :texture.filter/linear)
                    (set-mag-filter! :texture.filter/linear))
        font (generate-font generator parameter)
        font-data (data font)]
    (dispose! generator)
    (set-scale! font-data (/ quality-scaling))
    (set-markup-enabled! font-data true)
    (set-use-integer-positions! font use-integer-positions?)
    font))

(defn create-vampire-level [_]
  {:tiled-map (load-tmx-map "maps/vampire.tmx")
   :start-position [32 71]})

(defn get-layer
  [^MapLayers map-layers ^String layer-name]
  (.get map-layers layer-name))

(defn spawn-positions [tiled-map]
  (let [layer-name "creatures"
        property-key "id"
        layer (get-layer (get-layers tiled-map) layer-name)]
    (for [x (range (TiledMapTileLayer/.getWidth layer))
          y (range (TiledMapTileLayer/.getHeight layer))
          :let [cell (get-cell layer x y)]
          :when cell
          :let [value (pget (TiledMapTile/.getProperties (TiledMapTileLayer$Cell/.getTile cell)) property-key)]
          :when value]
      [[x y] value])))

(defn spawn-map-creatures [build-property tiled-map start-position fsms generate-id!]
  (mapcat (fn [[position creature-id]]
            (when (not= position start-position)
              [[:tx/spawn-entity
                (spawn-creature {:id (generate-id!)
                                 :position (mapv (partial + 0.5) position)
                                 :creature-property (build-property (keyword creature-id))
                                 :components {:entity/fsm {:fsm (:npc fsms)
                                                           :initial-state :npc-sleeping}
                                              :entity/faction :evil}})]]))
          (spawn-positions tiled-map)))

(defn player-ui-txs [info-text entity]
  (concat
    (map (fn [skill]
           [:tx/set-skill (:property/id skill) (:entity/image skill) (info-text skill)])
         (vals (:entity/skills entity)))
    (for [[slot grid] (:entity/inventory entity)
          x (range (count grid))
          y (range (count (grid 0)))
          :let [position [x y]
                item (get-in grid position)]
          :when item]
      [:tx/set-item [slot position] item])))

(defn handle-clicked-inventory-cell
  [player-eid cell]
  (let [entity @player-eid
        inventory (:entity/inventory entity)
        item-in-cell (item-at inventory cell)
        item-on-cursor (:entity/item-on-cursor entity)]
    (cond
      (and (not item-on-cursor) 
           item-in-cell)
      [[:tx/swap player-eid remove-item cell]
       [:tx/swap player-eid assoc :entity/item-on-cursor item-in-cell]
       [:tx/sound "bfxr_takeit.wav"]
       [:tx/remove-item cell]]

      (and (not item-on-cursor) (not item-in-cell))
      ; FIXME handle
      nil  

      ; TODO 2x more cases for not-valid-slot (cant place it here -> handle all cases -> clarity)
      (and item-on-cursor
           (not item-in-cell)
           (valid-slot? cell item-on-cursor))
      [[:tx/swap player-eid set-item cell item-on-cursor]
       [:tx/swap player-eid dissoc :entity/item-on-cursor]
       [:tx/sound "bfxr_itemput.wav"]
       [:tx/set-item cell item-on-cursor]]

      (and item-on-cursor
           item-in-cell
           (valid-slot? cell item-on-cursor))
      [[:tx/swap player-eid remove-item cell]
       [:tx/swap player-eid set-item cell item-on-cursor]
       [:tx/swap player-eid assoc :entity/item-on-cursor item-in-cell]
       [:tx/sound "bfxr_itemput.wav"]
       [:tx/remove-item cell]
       [:tx/set-item cell item-on-cursor]])))

(defn plane-points
  [^Frustum frustum]
  (.planePoints frustum))

(defn draw-cell-debug
  [factions-iterations filled-rect! viewport show-cell-entities? show-cell-occupied? show-potential-field-colors? grid]
  (let [camera (vp-camera viewport)
        points (mapv (fn [v3]
                       [(vec3-x v3) (vec3-y v3) (vec3-z v3)])
                     (plane-points (frustum camera)))
        frustum-points (take 4 points)
        left-x   (apply min (map first  frustum-points))
        right-x  (apply max (map first  frustum-points))
        bottom-y (apply min (map second frustum-points))
        top-y    (apply max (map second frustum-points))]
    (doseq [x (range (int left-x) (int right-x))
            y (range (int bottom-y) (+ 2 (int top-y)))
            :let [cell-atom (get-in grid [x y])]
            :when cell-atom
            :let [cell* @cell-atom]]
      (when (and show-cell-entities? (seq (:entities cell*)))
        (filled-rect! x y 1 1 [1 0 0 0.6]))
      (when (and show-cell-occupied? (seq (:occupied cell*)))
        (filled-rect! x y 1 1 [0 0 1 0.6]))
      (when-let [faction show-potential-field-colors?]
        (let [{:keys [distance]} (faction cell*)]
          (when distance
            (let [ratio (/ distance (factions-iterations faction))]
              (filled-rect! x y 1 1 [ratio (- 1 ratio) ratio 0.6]))))))))

(defn- draw-fn-grid [draw-line! leftx bottomy gridw gridh cellw cellh color]
  (let [w (* (float gridw) (float cellw))
        h (* (float gridh) (float cellh))
        topy (+ (float bottomy) (float h))
        rightx (+ (float leftx) (float w))]
    (doseq [idx (range (inc (float gridw)))
            :let [linex (+ (float leftx) (* (float idx) (float cellw)))]]
      (draw-line! [linex topy] [linex bottomy] color))
    (doseq [idx (range (inc (float gridh)))
            :let [liney (+ (float bottomy) (* (float idx) (float cellh)))]]
      (draw-line! [leftx liney] [rightx liney] color))))

(defn draw-tile-grid
  [draw-line! viewport]
  (let [camera (vp-camera viewport)
        points (mapv (fn [v3]
                       [(vec3-x v3) (vec3-y v3) (vec3-z v3)])
                     (plane-points (frustum camera)))
        frustum-points (take 4 points)
        left-x   (apply min (map first  frustum-points))
        bottom-y (apply min (map second frustum-points))]
    (draw-fn-grid draw-line!
                  (int left-x)
                  (int bottom-y)
                  (inc (int (world-width viewport)))
                  (+ 2 (int (world-height viewport)))
                  1
                  1
                  [1 1 1 0.8])))

(defn highlight-mouseover-tile
  [draw-rect! world-mouse-position grid]
  (let [[x y] (mapv int world-mouse-position)
        cell (when-let [cell-atom (get-in grid [x y])]
               @cell-atom)]
    (when (and cell (#{:air :none} (:movement cell)))
      (draw-rect! x y 1 1
                  (case (:movement cell)
                    :air [1 1 0 0.5]
                    :none [1 0 0 0.5])))))

(defn clickable-draw
  [v entity draw-text!]
  (let [{:keys [text]} v
        {:keys [entity/position entity/height entity/mouseover?]} entity]
    (when (and mouseover? text)
      (let [[x y] position]
        (draw-text! {:text text
                     :x x
                     :y (+ y (/ height 2))
                     :up? true})))))

(defn current-frame [{:keys [frames cnt frame-duration]}]
  (frames (min (int (/ (float cnt) (float frame-duration)))
               (dec (count frames)))))

(defn animation-tick*
  [{:keys [looping? cnt maxcnt] :as animation} delta-time]
  (let [maxcnt (float maxcnt)
        newcnt (+ (float cnt) (float delta-time))]
    (assoc animation :cnt (cond (< newcnt maxcnt) newcnt
                                looping? (min maxcnt (- newcnt maxcnt))
                                :else maxcnt))))

(defn animation-tick
  [entity delta-time]
  (let [{:keys [delete-after-stopped? looping? cnt maxcnt]} (:entity/animation entity)]
    (cond-> (update entity :entity/animation animation-tick* delta-time)
      (and delete-after-stopped?
           (not looping?)
           (>= cnt maxcnt))
      (assoc :entity/destroyed? true))))

(defn animation-draw
  [animation entity draw-tx-rg!]
  (draw-tx-rg! (current-frame animation)
               (:entity/position entity)
               {:center? true
                :rotation (or (:entity/rotation-angle entity) 0)}))

(defn image-draw
  [image entity draw-tx-rg!]
  (draw-tx-rg! image
               (:entity/position entity)
               {:center? true
                :rotation (or (:entity/rotation-angle entity) 0)}))

(defn line-render-draw
  [v entity draw-line! with-line-width!]
  (let [{:keys [thick? end color]} v
        position (:entity/position entity)]
    (if thick?
      (with-line-width! 4 #(draw-line! position end color))
      (draw-line! position end color))))

(defn mouseover?-draw
  [entity draw-ellipse! with-line-width! player]
  (let [{:keys [entity/position entity/width entity/height entity/faction]} entity
        color (cond (= faction (enemy (:entity/faction player)))
                    [1 0 0 0.4]
                    (= faction (:entity/faction player))
                    [0 1 0 0.4]
                    :else
                    [1 1 1 0.4])]
    (with-line-width! 5
      #(draw-ellipse! position
                      (/ width 2)
                      (/ height 2)
                      color))))

(defn stats-draw
  [entity filled-rect! get-unit-scale]
  (let [ratio (val-max-ratio (get-hitpoints (:entity/stats entity)))]
    (when (or (< ratio 1) (:entity/mouseover? entity))
      (let [{:keys [entity/position entity/width entity/height]} entity
            [x y] position
            x (- x (/ width  2))
            y (+ y (/ height 2))
            unit-scale (get-unit-scale)
            height (* 5 unit-scale)
            border (* 1 unit-scale)]
        (filled-rect! x y width height [0 0 0 1])
        (filled-rect! (+ x border)
                      (+ y border)
                      (- (* width ratio) (* 2 border))
                      (- height (* 2 border))
                      (cond
                        (> ratio 0.75) [0 0.8 0 1]
                        (> ratio 0.5) [0 0.5 0 1]
                        (> ratio 0.25) [0.5 0.5 0 1]
                        :else [0.5 0 0 1]))))))

(defn string-effect-draw
  [v entity draw-text! get-unit-scale]
  (let [{:keys [text]} v
        [x y] (:entity/position entity)]
    (draw-text! {:text text
                 :x x
                 :y (+ y
                       (/ (:entity/height entity) 2)
                       (* 5 (get-unit-scale)))
                 :scale 2
                 :up? true})))

(defn temp-modifier-draw
  [entity draw-filled-circle!]
  (draw-filled-circle! (:entity/position entity) 0.5 [0.5 0.5 0.5 0.4]))

(defn npc-sleeping-draw
  [entity draw-text!]
  (let [{:keys [entity/position entity/height]} entity
        [x y] position]
    (draw-text! {:text "zzz"
                 :x x
                 :y (+ y (/ height 2))
                 :up? true})))

(defn stunned-draw
  [entity draw-circle!]
  (draw-circle! (:entity/position entity) 0.5 [1 1 1 0.6]))

(defn- draw-entity-rectangle!
  [draw-rect! entity color]
  (let [{:keys [entity/position entity/width entity/height]} entity
        [x y] [(- (position 0) (/ width 2))
               (- (position 1) (/ height 2))]]
    (draw-rect! x y width height color)))

(defn draw-entities!
  [draw-component! draw-rect! line-of-sight? active-entities player-entity show-body-bounds? render-z-order render-layers]
  (doseq [[z-order entities] (sort-by (comp render-z-order key) <
                                      (group-by :entity/z-order (map deref active-entities)))
          render-layer render-layers
          entity entities
          :when (or (= z-order :z-order/effect)
                    (line-of-sight? player-entity entity))]
    (when show-body-bounds?
      (draw-entity-rectangle! draw-rect!
                              entity
                              (if (:entity/collides? entity)
                                [1 1 1 1]
                                [0.5 0.5 0.5 1])))
    (doseq [[k v] entity
            :when (get render-layer k)]
      (draw-component! k v entity))))

(defn outer-rectangle
  [{[x y] :position :keys [radius]}]
  (let [radius (float radius)
        size (* radius 2)]
    {:x (- (float x) radius)
     :y (- (float y) radius)
     :width  size
     :height size}))

(defn as-circle ^Circle [x]
  x)

(defn as-rectangle ^Rectangle [x]
  x)

(defn overlaps?* [circle rectangle]
  (Intersector/overlaps (as-circle circle) 
                        (as-rectangle rectangle)))

(defn make-circle
  [x y radius]
  (Circle. (float x) (float y) (float radius)))

(defn get-friendlies-for-alert [eid faction grid]
  (let [alert-circle {:position (:entity/position @eid)
                      :radius 4}
        [x y] (:position alert-circle)
        gdx-circle (make-circle x y (:radius alert-circle))]
    (->> alert-circle
         outer-rectangle
         touched-tiles*
         (keep #(get-in grid %))
         (map deref)
         (into #{} (mapcat :entities))
         (filter #(overlaps?* gdx-circle (rectangle @%)))
         (filter #(= (:entity/faction @%) faction)))))

(defn alert-friendlies-after-duration-tick
  [v eid _delta-time timer-stopped? grid tx-event-txs]
  (let [{:keys [counter faction]} v]
    (when (timer-stopped? counter)
      (into [[:tx/swap eid assoc :entity/destroyed? true]]
            (apply concat
                   (for [friendly-eid (get-friendlies-for-alert eid faction grid)
                         ; TODO called on projectiles
                         :when (:entity/fsm @friendly-eid)]
                     (tx-event-txs friendly-eid :alert)))))))

(defn string-effect-tick
  [v eid _delta-time timer-stopped?]
  (let [{:keys [counter]} v]
    (when (timer-stopped? counter)
      [[:tx/swap eid dissoc :entity/string-effect]])))

(defn skills-tick
  [v eid _delta-time timer-stopped?]
  (for [{:keys [skill/cooling-down?] :as skill} (vals v)
        :when (and cooling-down?
                   (timer-stopped? cooling-down?))]
    [:tx/swap eid assoc-in [:entity/skills (:property/id skill) :skill/cooling-down?] false]))

(defn temp-modifier-tick
  [v eid _delta-time timer-stopped?]
  (let [{:keys [modifiers counter]} v]
    (when (timer-stopped? counter)
      [[:tx/swap eid dissoc :entity/temp-modifier]
       [:tx/swap eid update :entity/stats remove-mods modifiers]])))

(defn projectile-collision-tick
  [v eid delta-time grid applicable-effect-txs]
  (let [{:keys [entity-effects already-hit-bodies piercing? direction speed]} v
        entity (update @eid :entity/position
                       #(mapv (fn [p d] (+ p (* d speed delta-time))) % direction))
        touched-cells (map deref (keep #(get-in grid %) (touched-tiles entity)))
        hit-entity (first (filter #(and (not (contains? already-hit-bodies %))
                                        (not= (:entity/faction entity)
                                              (:entity/faction @%))
                                        (:entity/collides? @%)
                                        (overlaps? entity
                                                   @%))
                                  (into #{} (mapcat :entities) touched-cells)))
        destroy? (or (and hit-entity (not piercing?))
                     (some #(cell-blocked? % (:entity/z-order entity)) touched-cells))]
    (concat [[:tx/swap eid assoc :entity/position (:entity/position entity)]
             [:tx/update-position eid]]
            (when hit-entity
              [[:tx/swap eid assoc-in [:entity/projectile-collision :already-hit-bodies]
                (conj already-hit-bodies hit-entity)]])
            (when destroy?
              [[:tx/swap eid assoc :entity/destroyed? true]])
            (when hit-entity
              (applicable-effect-txs {:effect/source eid
                                      :effect/target hit-entity}
                                     entity-effects)))))

(defn projectile-effect [v effect-ctx generate-id! create-timer]
  (let [source (:effect/source effect-ctx)
        source* @source
        direction (:effect/target-direction effect-ctx)
        size (:projectile/size v)]
    [[:tx/spawn-entity (spawn-projectile
                         {:id (generate-id!)
                          :position (mapv + (:entity/position source*)
                                          (v2-scale direction
                                                    (+ (/ (:entity/width source*) 2) size 0.1)))
                          :direction direction
                          :faction (:entity/faction source*)}
                         v
                         create-timer)]]))

(defn- double-ray-endpositions
  [[start-x start-y]
   [target-x target-y]
   path-w]
  {:pre [(< path-w 0.98)]}
  (let [path-w (+ path-w 0.02)
        v (v2-direction [start-x start-y]
                        [target-y target-y])
        [normal1 normal2] (v2-normal-vectors v)
        normal1 (v2-scale normal1 (/ path-w 2))
        normal2 (v2-scale normal2 (/ path-w 2))
        start1  (mapv + [start-x  start-y]  normal1)
        start2  (mapv + [start-x  start-y]  normal2)
        target1 (mapv + [target-x target-y] normal1)
        target2 (mapv + [target-x target-y] normal2)]
    [start1 target1 start2 target2]))

(defn- affected-targets
  [active-entities line-of-sight? entity]
  (->> active-entities
       (filter #(:entity/species @%))
       (filter #(line-of-sight? entity @%))
       (remove #(:entity/player? @%))))

(def ^:private spiderweb-modifiers {:modifier/movement-speed {:op/mult -50}})
(def ^:private spiderweb-duration 5)

(defn spawn-animation [game-db position animation-k id]
  (assert (keyword? animation-k))
  (let [{:keys [entity/animation]} (safe-get game-db animation-k)]
    {:entity/id id
     :entity/position position
     :entity/width 0.5
     :entity/height 0.5
     :entity/z-order :z-order/effect
     :entity/animation (create-animation (assoc animation :delete-after-stopped? true))}))

(defn spawn-effect* [v effect-ctx game-db fsms generate-id!]
  (let [source (:effect/source effect-ctx)
        position (:effect/target-position effect-ctx)]
    [[:tx/sound "bfxr_curse.wav"]
     [:tx/spawn-entity (spawn-animation game-db position :audiovisuals/spawn (generate-id!))]
     [:tx/spawn-entity (spawn-creature {:id (generate-id!)
                                        :position position
                                        :creature-property v
                                        :components {:entity/fsm {:fsm (:npc fsms)
                                                                  :initial-state :npc-idle}
                                                     :entity/faction (:entity/faction @source)}})]]))

(defn target-all-effect [v effect-ctx affected-targets applicable-effect-txs generate-id! create-timer]
  (let [source (:effect/source effect-ctx)
        source* @source]
    (mapcat (fn [target]
              (cons [:tx/spawn-entity
                     (spawn-line {:id (generate-id!)
                                  :start (:entity/position source*)
                                  :end (:entity/position @target)
                                  :duration 0.05
                                  :color [1 0 0 0.75]
                                  :thick? true}
                                 create-timer)]
                    (applicable-effect-txs {:effect/source source
                                            :effect/target target}
                                           (:entity-effects v))))
            (affected-targets source*))))

(defn convert-effect [_v effect-ctx game-db generate-id!]
  (let [source (:effect/source effect-ctx)
        target (:effect/target effect-ctx)]
    [[:tx/sound "bfxr_burrow.wav"]
     [:tx/spawn-entity (spawn-animation game-db (:entity/position @target) :audiovisuals/convert (generate-id!))]
     [:tx/swap target assoc :entity/faction (:entity/faction @source)]]))

(defn target-entity-effect [v effect-ctx game-db applicable-effect-txs generate-id! create-timer]
  (let [source (:effect/source effect-ctx)
        target (:effect/target effect-ctx)
        body        @source
        target-body @target
        {:keys [maxrange entity-effects]} v]
    (if (in-range? body target-body maxrange)
      (cons [:tx/spawn-entity
             (spawn-line {:id (generate-id!)
                          :start (start-point body target-body)
                          :end (:entity/position target-body)
                          :duration 0.05
                          :color [1 0 0 0.75]
                          :thick? true}
                         create-timer)]
            (applicable-effect-txs effect-ctx entity-effects))
      [[:tx/sound "bfxr_fisthit.wav"]
       [:tx/spawn-entity (spawn-animation game-db (end-point body target-body maxrange) :audiovisuals/hit-ground (generate-id!))]])))

(defn damage-effect [v effect-ctx game-db create-timer generate-id! kill-txs tx-event-txs]
  (let [source (:effect/source effect-ctx)
        target (:effect/target effect-ctx)
        source* @source
        target* @target
        hp (get-hitpoints (:entity/stats target*))]
    (cond
      (zero? (hp 0))
      nil

      (not (:entity/stats target*))
      nil

      (and (:entity/stats source*)
           (:entity/stats target*)
           (< (rand) (effective-armor-save (:entity/stats source*) (:entity/stats target*))))
      [[:tx/swap target add-text-effect "[WHITE]ARMOR" 0.3 create-timer]]

      :else
      (let [min-max (if (:entity/stats source*)  ; projectiles dont have ....
                      (:damage/min-max (calc-damage (:entity/stats source*)
                                                    (:entity/stats target*)
                                                    v))
                      (:damage/min-max v))
            dmg-amount (let [[lower upper] min-max]
                         (+ lower (rand-int (inc (- upper lower)))))

            new-hp-val (max (- (hp 0) dmg-amount)
                            0)
            dmg-text (str "[RED]" dmg-amount "[]")]
        (concat
          [[:tx/swap target assoc-in [:entity/stats :stats/hp 0] new-hp-val]
           [:tx/swap target add-text-effect dmg-text 0.3 create-timer]
           [:tx/sound "bfxr_normalhit.wav"]
           [:tx/spawn-entity (spawn-animation game-db (:entity/position target*) :audiovisuals/damage (generate-id!))]]
          (if (zero? new-hp-val)
            (kill-txs target)
            (tx-event-txs target :alert)))))))

(defn kill-effect [_v effect-ctx kill-txs]
  (kill-txs (:effect/target effect-ctx)))

(defn spiderweb-effect [_v effect-ctx create-timer]
  (let [target (:effect/target effect-ctx)]
    ; TODO stacking? (if already has k ?) or reset counter ? (see string-effect too)
    (when-not (:entity/temp-modifier @target)
      [[:tx/swap target assoc :entity/temp-modifier {:modifiers spiderweb-modifiers
                                                     :counter (create-timer spiderweb-duration)}]
       [:tx/swap target update :entity/stats add-mods spiderweb-modifiers]])))


; maybe the whole 'active-skill' or 'delayed-action'
; needs to be ONE data structure
; and projectile effects we do separate (first without schema/db later we see?)
; or even skill can do without schema/db?

; also lets make one 'type' for each as var for now?
; keys together

(defn effect-applicable? [[k v] effect-ctx]
  (case k
    :effects/projectile (:effect/target-direction effect-ctx)
    :effects/spawn (and (:entity/faction @(:effect/source effect-ctx))
                        (:effect/target-position effect-ctx))
    :effects/target-all true
    :effects/target-entity (and (:effect/target effect-ctx)
                                (seq (filter #(effect-applicable? % effect-ctx) (:entity-effects v))))
    :effects.target/convert (let [source (:effect/source effect-ctx)
                                  target (:effect/target effect-ctx)]
                              (and target
                                   (= (:entity/faction @target)
                                      (enemy (:entity/faction @source)))))
    :effects.target/damage (and (:effect/target effect-ctx)
                                #_(:stats/hp @target))
    :effects.target/kill (and (:effect/target effect-ctx)
                              (:entity/fsm @(:effect/target effect-ctx)))
    :effects.target/melee-damage (effect-applicable? [:effects.target/damage (melee-damage @(:effect/source effect-ctx))]
                                                     effect-ctx)
    :effects.target/spiderweb (:entity/stats @(:effect/target effect-ctx))
    :effects.target/stun (and (:effect/target effect-ctx)
                              (:entity/fsm @(:effect/target effect-ctx)))))

(defn effects->txs [foo** effect-ctx effects game-db fsms generate-id! create-timer tx-event-txs kill-txs affected-targets*]
  (mapcat (fn [[k v]]
            (case k
              :effects/projectile (projectile-effect v effect-ctx generate-id! create-timer)
              :effects/spawn (spawn-effect* v effect-ctx game-db fsms generate-id!)
              :effects/target-all (target-all-effect v effect-ctx affected-targets* foo** generate-id! create-timer)
              :effects/target-entity (target-entity-effect v effect-ctx game-db foo** generate-id! create-timer)
              :effects.target/convert (convert-effect v effect-ctx game-db generate-id!)
              :effects.target/damage (damage-effect v effect-ctx game-db create-timer generate-id! kill-txs tx-event-txs)
              :effects.target/kill (kill-effect v effect-ctx kill-txs)
              :effects.target/melee-damage (damage-effect (melee-damage @(:effect/source effect-ctx)) effect-ctx game-db create-timer generate-id! kill-txs tx-event-txs)
              :effects.target/spiderweb (spiderweb-effect v effect-ctx create-timer)
              :effects.target/stun (let [duration v]
                                     (tx-event-txs (:effect/target effect-ctx) :stun duration))))
          (filter #(effect-applicable? % effect-ctx) effects)))

(defn effect-useful? [[k v] effect-ctx ray-blocked?]
  (case k
    :effects/projectile
    (let [{:keys [projectile/max-range] :as projectile} v
          source-p (:entity/position @(:effect/source effect-ctx))
          target-p (:entity/position @(:effect/target effect-ctx))]
      (and (not (let [[start1 target1 start2 target2] (double-ray-endpositions source-p
                                                                               target-p
                                                                               (:projectile/size projectile))]
                  (or
                    (ray-blocked? start1 target1)
                    (ray-blocked? start2 target2))))
           (< (v2-distance source-p target-p)
              max-range)))

    :effects/target-all
    false

    :effects/target-entity
    (in-range? @(:effect/source effect-ctx)
               @(:effect/target effect-ctx)
               (:maxrange v))

    true))

(defn effects-applicable? [effects effect-ctx]
  (seq (filter #(effect-applicable? % effect-ctx) effects)))

(defn effects-useful? [effects effect-ctx raycaster-blocked?]
  (->> effects
       (filter (fn [e] (effect-applicable? e effect-ctx)))
       (some (fn [e] (effect-useful? e effect-ctx raycaster-blocked?)))))

(defn active-skill-draw
  [{:keys [skill effect-ctx counter]}
   entity
   draw-filled-circle!
   draw-sector!
   draw-tx-rg!
   draw-line!
   active-entities
   line-of-sight?
   timer-ratio
   active-skill-radius]
  (let [{:keys [entity/image skill/effects]} skill
        radius active-skill-radius
        action-counter-ratio (timer-ratio counter)
        [x y] (:entity/position entity)
        y (+ (float y)
             (float (/ (:entity/height entity) 2))
             (float 0.15))
        center [x (+ y radius)]]
    (draw-filled-circle! center radius [1 1 1 0.125])
    (draw-sector! center
                  radius
                  (math/to-radians 90)
                  (math/to-radians (* (float action-counter-ratio) 360))
                  [1 1 1 0.5])
    (draw-tx-rg! image [(- (float x) radius) y] {})
    (doseq [[k v] effects]
      (case k
        :effects/target-all
        (let [source (:effect/source effect-ctx)
              source* @source]
          (doseq [target* (map deref (affected-targets active-entities line-of-sight? source*))]
            (draw-line! (:entity/position source*)
                        (:entity/position target*)
                        [1 0 0 0.5])))

        :effects/target-entity
        (when-let [target (:effect/target effect-ctx)]
          (let [source (:effect/source effect-ctx)
                body        @source
                target-body @target
                maxrange (:maxrange v)]
            (draw-line! (start-point body target-body)
                        (end-point body target-body maxrange)
                        (if (in-range? body target-body maxrange)
                          [1 0 0 0.5]
                          [1 1 0 0.5]))))

        nil))))

(defn usable-state [{:keys [skill/cooling-down? skill/effects] :as skill} entity effect-ctx]
  (cond
    cooling-down?
    :cooldown

    (> (:skill/cost skill) ((get-mana (:entity/stats entity)) 0))
    :not-enough-mana

    (not (effects-applicable? effects effect-ctx))
    :invalid-params

    :else
    :usable))

(defn choose-skill [raycaster-blocked? entity effect-ctx]
  (->> entity
       :entity/skills
       vals
       (sort-by :skill/cost)
       reverse
       (filter #(and (= :usable (usable-state % entity effect-ctx))
                     (effects-useful? (:skill/effects %) effect-ctx raycaster-blocked?)))
       first))

(defn active-skill-tick
  [{:keys [skill effect-ctx counter]} 
   eid 
   line-of-sight? 
   applicable-effect-txs 
   timer-stopped?
   tx-event-txs]
  (let [source (:effect/source effect-ctx)
        target (:effect/target effect-ctx)
        effect-ctx (if (and target
                            (not (:entity/destroyed? @target))
                            (line-of-sight? @source @target))
                     effect-ctx
                     (dissoc effect-ctx :effect/target))]
    (cond
      (not (effects-applicable? (:skill/effects skill) effect-ctx))
      (tx-event-txs eid :action-done)

      (timer-stopped? counter)
      (concat (applicable-effect-txs effect-ctx (:skill/effects skill))
              (tx-event-txs eid :action-done)))))

(defn delete-after-duration-tick
  [v eid _delta-time timer-stopped?]
  (when (timer-stopped? v)
    [[:tx/swap eid assoc :entity/destroyed? true]]))

(defn stunned-tick
  [v eid _delta-time timer-stopped? tx-event-txs]
  (let [{:keys [counter]} v]
    (when (timer-stopped? counter)
      (tx-event-txs eid :effect-wears-off))))

(defn npc-sleeping-tick
  [_v eid _delta-time grid tx-event-txs]
  (let [entity @eid]
    (when-let [distance (nearest-enemy-distance grid entity)]
      (when (<= distance (get-value (:entity/stats entity) :stats/aggro-range))
        (tx-event-txs eid :alert)))))

(defn start-action-txs [eid skill effect-ctx create-timer tx-event-txs]
  (let [cost (:skill/cost skill)]
    (concat
      [[:tx/swap eid update :entity/stats (fn [stats]
                                            (let [mana-val ((get-mana stats) 0)]
                                              (assert (<= cost mana-val))
                                              (assoc-in stats [:stats/mana 0] (- mana-val cost))))]
       [:tx/swap eid assoc-in [:entity/skills (:property/id skill) :skill/cooling-down?] (create-timer (:skill/cooldown skill))]
       [:tx/sound (:skill/start-action-sound skill)]]
      (tx-event-txs eid :start-action [skill effect-ctx]))))

(defn npc-idle-tick
  [_v eid _delta-time line-of-sight? grid choose-skill create-timer tx-event-txs]
  (let [entity @eid
        target (nearest-enemy grid entity)
        target (when (and target
                          (line-of-sight? entity @target))
                 target)
        effect-ctx {:effect/source eid
                    :effect/target target
                    :effect/target-direction (when target
                                               (direction entity @target))}]
    (if-let [skill (choose-skill entity effect-ctx)]
      (start-action-txs eid skill effect-ctx create-timer tx-event-txs)
      (tx-event-txs eid :movement-direction (or (find-direction grid eid)
                                                [0 0])))))

(def float-rounding-error (double 0.000001))

(defn nearly-equal?
  ([x y]
   (nearly-equal? x y float-rounding-error))
  ([a b epsilon]
   (<= (Math/abs (double (- a b)))
       epsilon)))

(defn movement-tick
  [v eid delta-time grid max-speed]
  (let [{:keys [direction
                speed]
         :as movement} v]
    (assert (<= 0 speed max-speed)
            (pr-str speed))
    (assert (vector? direction))
    (assert (or (zero? (v2-length direction))
                (nearly-equal? 1 (v2-length direction)))
            (str "cannot understand direction: " (pr-str direction)))
    (when-not (or (zero? (v2-length direction))
                  (nil? speed)
                  (zero? speed))
      (when-let [body (try-move-solid-body grid @eid (:entity/id @eid) (assoc movement :delta-time delta-time))]
        [[:tx/swap eid assoc :entity/position (:entity/position body)]
         [:tx/update-position eid]]))))

(defn npc-moving-tick
  [v eid delta-time timer-stopped? grid max-speed tx-event-txs]
  (concat (movement-tick v eid delta-time grid max-speed)
          (when (timer-stopped? (:timer v))
            (tx-event-txs eid :timer-finished))))

(defn ->HorizontalGroup [& {:keys [space pad]}]
  (doto (HorizontalGroup.)
    (.space (float space))
    (.pad pad)))

(defn create-action-bar []
  (let [table (->Table)]
    (pad! (cell-defaults table) 2)
    (doto (add-cell! table (doto (->HorizontalGroup :space 2 :pad 2)
                              (set-name! "moon.ui.action-bar.horizontal-group")
                              (set-user-object! (button-group))))
      (expand!)
      (bottom!))
    (row! table)
    (doto table
      (pack!)
      (set-fill-parent! true)
      (set-name! "moon.ui.action-bar"))))

(defn destroy-entities
  [game-db entity-ids generate-id!]
  (mapcat (fn [eid]
            (cons [:tx/remove-entity eid]
                  (mapcat (fn [[k v]]
                            (case k
                              :entity/destroy-audiovisual
                              [[:tx/sound
                                (case v
                                  :audiovisuals/creature-die "bfxr_defaultmonsterdeath.wav"
                                  :audiovisuals/hit-wall "bfxr_projectile_wallhit.wav")]
                               [:tx/spawn-entity (spawn-animation game-db (:entity/position @eid) v (generate-id!))]]
                              nil))
                          @eid)))
          (filter (comp :entity/destroyed? deref) (vals @entity-ids))))

(defn- movement-vector []
  (let [r (when (key-pressed? (input) keys-d) [1  0])
        l (when (key-pressed? (input) keys-a) [-1 0])
        u (when (key-pressed? (input) keys-w) [0  1])
        d (when (key-pressed? (input) keys-s) [0 -1])]
    (when (or r l u d)
      (let [v (v2-normalise (reduce #(mapv + %1 %2) [0 0] (remove nil? [r l u d])))]
        (when (pos? (v2-length v))
          v)))))

(defn selected-skill [action-bar]
  (let [horizontal-group (find-actor action-bar "moon.ui.action-bar.horizontal-group")
        button-group (user-object horizontal-group)]
    (when-let [skill-button (bg-checked button-group)]
      (user-object skill-button))))

(defn validate-hum [schema value]
  (when-not (m/validate schema value)
    (throw (ex-info (str (me/humanize (m/explain schema value)))
                    {:value value
                     :schema (m/form schema)}))))

(defn malli-form [schemas schema]
  (case (first schema)
    :s/animation
    [:map {:closed true}
     [:animation/frames :some]
     [:animation/frame-duration pos?]
     [:animation/looping? :boolean]]

    :s/boolean
    :boolean

    :s/enum
    (apply vector :enum (rest schema))

    :s/image
    [:map {:closed true}
     [:image/file :string]
     [:image/bounds {:optional true} [:vector {:size 4} nat-int?]]]

    :s/map
    (let [ks (second schema)] 
      (apply vector :map {:closed true}
             (for [k ks
                   :let [k? (keyword? k)
                         schema-props (if k? nil (k 1))
                         k (if k? k (k 0))]]
               (do
                 (assert (keyword? k))
                 (assert (or (nil? schema-props) (map? schema-props)) (pr-str ks))
                 [k schema-props (malli-form schemas (get schemas k))]))))

    :s/number
    (case (second schema)
      :int     int?
      :nat-int nat-int?
      :any     number?
      :pos     pos?
      :pos-int pos-int?)

    :s/one-to-many
    [:set [:qualified-keyword {:namespace (keyword (name (second schema)))}]]

    :s/one-to-one
    [:qualified-keyword {:namespace (keyword (name (second schema)))}]

    :s/qualified-keyword
    (apply vector :qualified-keyword (rest schema))

    :s/some
    :some

    :s/sound
    :string

    :s/string
    :string

    :s/val-max
    val-max-schema
    ))

(defn malli-schema [schemas k]
  (m/schema (malli-form schemas (get schemas k))))

(defn create-db [schemas properties]
  (assert (or (empty? properties)
              (apply distinct? (map :property/id properties))))
  (doseq [property properties
          :let [k (keyword "properties" (namespace (:property/id property)))]]
    (validate-hum (malli-schema schemas k) property))
  (zipmap (map :property/id properties) properties))

(defn set-x! [^Vector3 v x]
  (set! (.x v) x))

(defn set-y! [^Vector3 v y]
  (set! (.y v) y))

(defn set-z! [^Vector3 v z]
  (set! (.z v) z))

(defn update-xy! [camera [x y]]
  (let [pos (position camera)]
    (set-x! pos x)
    (set-y! pos y)
    (update! camera)))

(defn set-camera-position!* [viewport xy]
  (update-xy! (vp-camera viewport) xy))

(defn tx-event-txs* 
  [create-entity-state entity-state-exit! eid event & [params]]
  (let [fsm (:entity/fsm @eid)
        _ (assert fsm (str "entity doesnt have fsm - keys: " (keys @eid)))
        old-state-k (:state fsm)
        new-fsm (fsm/fsm-event fsm event)
        new-state-k (:state new-fsm)]
    (when-not (= old-state-k new-state-k)
      (let [old-state-obj (let [k (:state (:entity/fsm @eid))] 
                            [k (k @eid)])
            state-args (if params 
                         [new-state-k params]
                         [new-state-k nil])
            new-state-obj [new-state-k (create-entity-state state-args @eid)]]
        (concat [[:tx/swap eid assoc :entity/fsm new-fsm]
                 [:tx/swap eid assoc new-state-k (new-state-obj 1)]
                 [:tx/swap eid dissoc old-state-k]]
                (entity-state-exit! eid old-state-obj))))))

; initial npc-idle npc-sleeping player-idle no create here
(def entity-states
  {
   :player-dead  {:create (fn [v _entity _create-timer] v)}
   :npc-dead     {:create (fn [v _entity _create-timer] v)}
   :npc-idle     {:create (fn [v _entity _create-timer] v)}
   :npc-sleeping {:create (fn [v _entity _create-timer] v)}
   :player-idle  {:create (fn [v _entity _create-timer] v)}
   :active-skill {:create 
                  (fn [[skill effect-ctx] entity create-timer]
                    {:skill skill
                     :effect-ctx effect-ctx
                     :counter (create-timer (/ (:skill/action-time skill)
                                               (or (get-value (:entity/stats entity)
                                                              (:skill/action-time-modifier-key skill))
                                                   1)))})
                  }
   :stunned {:create 
             (fn [v _entity create-timer]
               {:counter (create-timer v)})
             }
   :player-moving {:create 
                   (fn [v entity _create-timer]
                     {:direction v
                      :speed (or (get-value (:entity/stats entity) :stats/movement-speed)
                                 0)})
                   }
   :npc-moving {:create 
                (fn [v entity create-timer]
                  {:direction v
                   :speed (or (get-value (:entity/stats entity) :stats/movement-speed)
                              0)
                   :timer (create-timer (* (get-value (:entity/stats entity) :stats/reaction-time)
                                           0.016))})
                }
   })

(defn entity-state-exit! [eid [k _v] create-timer generate-id!]
  (case k
    :npc-sleeping
    [[:tx/swap eid add-text-effect "[WHITE]!" 1 create-timer]
     [:tx/spawn-entity {:entity/id (generate-id!)
                        :entity/position (:entity/position @eid)
                        :entity/width 0.5
                        :entity/height 0.5
                        :entity/z-order :z-order/effect
                        :entity/alert-friendlies-after-duration
                        {:counter (create-timer 0.2)
                         :faction (:entity/faction @eid)}}]]

    nil))

(defn kill-txs* [tx-event-txs eid]
  (concat (tx-event-txs eid :kill)
          (if (:entity/player? @eid)
            [[:tx/sound "bfxr_playerdeath.wav"]
             [:tx/modal {:title "YOU DIED - again!"
                         :text "Good luck next time!"
                         :button-text "OK"
                         :on-click (fn [])}]]
            [[:tx/swap eid assoc :entity/destroyed? true]])))

(defn interaction-state->txs [[k params] inventory-visible? player-eid generate-id! create-timer* tx-event-txs]
  (case k
    :interaction-state/mouseover-actor
    nil

    :interaction-state/drop-item-on-cursor
    (let [item params]
      [[:tx/swap player-eid dissoc :entity/item-on-cursor]
       [:tx/sound "bfxr_itemputground.wav"]
       [:tx/spawn-entity (spawn-item (:entity/position @player-eid) item (generate-id!))]])

    :interaction-state/clickable-mouseover-eid
    (let [{:keys [clicked-eid in-click-range?]} params]
      (if in-click-range?
        (case (:type (:entity/clickable @clicked-eid))
          :clickable/player
          [[:tx/toggle-inventory-visible]]

          :clickable/item
          (let [item (:entity/item @clicked-eid)]
            (cond
              (inventory-visible?)
              [[:tx/swap clicked-eid assoc :entity/destroyed? true]
               [:tx/swap player-eid assoc :entity/item-on-cursor item]
               [:tx/sound "bfxr_takeit.wav"]]

              (can-pickup-item? (:entity/inventory @player-eid) item)
              (do
                (assert (valid-item? item))
                (let [[cell cell-item] (can-pickup-item? (:entity/inventory @player-eid) item)]
                  (assert cell)
                  (assert (nil? cell-item))
                  [[:tx/swap clicked-eid assoc :entity/destroyed? true]
                   [:tx/sound "bfxr_pickup.wav"]
                   [:tx/swap player-eid set-item cell item]
                   [:tx/set-item cell item]]))

              :else
              [[:tx/sound "bfxr_denied.wav"]
               [:tx/show-message "Your Inventory is full"]])))
        [[:tx/sound "bfxr_denied.wav"]
         [:tx/show-message "Too far away"]]))

    :interaction-state.skill/usable
    (let [[skill effect-ctx] params]
      (start-action-txs player-eid skill effect-ctx create-timer* tx-event-txs))

    :interaction-state.skill/not-usable
    (let [state params]
      [[:tx/sound "bfxr_denied.wav"]
       [:tx/show-message (case state
                           :cooldown "Skill is still on cooldown"
                           :not-enough-mana "Not enough mana"
                           :invalid-params "Cannot use this here")]])

    :interaction-state/no-skill-selected
    [[:tx/sound "bfxr_denied.wav"]
     [:tx/show-message "No selected skill"]]))

(defn get-cursor-key [player-eid interaction-state] ; doesnt handle item on cursor swap/place/etc. cases?
  (let [eid player-eid
        entity @eid
        state-k (:state (:entity/fsm entity))
        cursor-fn (get {
                        :player-dead :cursors/black-x
                        :active-skill :cursors/sandclock
                        :stunned :cursors/denied
                        :player-moving :cursors/walking
                        :player-idle (fn
                                       [eid]
                                       (let [[k params] interaction-state]
                                         (case k
                                           :interaction-state/mouseover-actor
                                           (let [[actor-type params] params
                                                 inventory-cell-with-item? (and (= actor-type :mouseover-actor/inventory-cell)
                                                                                (let [inventory-slot params]
                                                                                  (item-at (:entity/inventory @eid) inventory-slot)))]
                                             (cond
                                               inventory-cell-with-item?
                                               :cursors/hand-before-grab

                                               (= actor-type :mouseover-actor/window-title-bar)
                                               :cursors/move-window

                                               (= actor-type :mouseover-actor/button)
                                               :cursors/over-button

                                               (= actor-type :mouseover-actor/unspecified)
                                               :cursors/default

                                               :else
                                               :cursors/default))

                                           :interaction-state/drop-item-on-cursor
                                           :cursors/hand-grab ; FIXME better cursor ? or no different cursor?
                                           ; text what is current interaction state?

                                           :interaction-state/clickable-mouseover-eid
                                           (let [{:keys [clicked-eid
                                                         in-click-range?]} params]
                                             (case (:type (:entity/clickable @clicked-eid))
                                               :clickable/item (if in-click-range?
                                                                 :cursors/hand-before-grab
                                                                 :cursors/hand-before-grab-gray)
                                               :clickable/player :cursors/bag))

                                           :interaction-state.skill/usable
                                           :cursors/use-skill

                                           :interaction-state.skill/not-usable
                                           :cursors/skill-not-usable

                                           :interaction-state/no-skill-selected
                                           :cursors/no-skill-selected)))}
                       state-k)]
    (if (keyword? cursor-fn)
      cursor-fn
      (cursor-fn eid))))

(defn tick-component-txs [[k v] eid delta-time timer-stopped? grid tx-event-txs mk-effect-txs max-speed create-timer* choose-skill line-of-sight?*]
  (case k
    :entity/animation [[:tx/swap eid animation-tick delta-time]]
    :entity/alert-friendlies-after-duration (alert-friendlies-after-duration-tick v eid delta-time timer-stopped? grid tx-event-txs)
    :entity/string-effect (string-effect-tick v eid delta-time timer-stopped?)
    :entity/skills (skills-tick v eid delta-time timer-stopped?)
    :entity/temp-modifier (temp-modifier-tick v eid delta-time timer-stopped?)
    :entity/projectile-collision (projectile-collision-tick v eid delta-time grid mk-effect-txs)
    :active-skill (active-skill-tick v eid line-of-sight?* mk-effect-txs timer-stopped? tx-event-txs)
    :entity/delete-after-duration (delete-after-duration-tick v eid delta-time timer-stopped?)
    :stunned (stunned-tick v eid delta-time timer-stopped? tx-event-txs)
    :player-moving (movement-tick v eid delta-time grid max-speed)
    :npc-moving (npc-moving-tick v eid delta-time timer-stopped? grid max-speed tx-event-txs)
    :npc-sleeping (npc-sleeping-tick v eid delta-time grid tx-event-txs)
    :npc-idle (npc-idle-tick v eid delta-time line-of-sight?* grid choose-skill create-timer* tx-event-txs)
    nil))

(defn create-interaction-state [mouseover-actor-info world-mouse-position get-selected-skill player-eid mouseover-eid]
  (let [item-on-cursor (:entity/item-on-cursor @player-eid)]
    (cond
      mouseover-actor-info
      [:interaction-state/mouseover-actor mouseover-actor-info]

      item-on-cursor
      [:interaction-state/drop-item-on-cursor item-on-cursor]

      (and mouseover-eid
           (:entity/clickable @mouseover-eid))
      [:interaction-state/clickable-mouseover-eid
       {:clicked-eid mouseover-eid
        :in-click-range? (< (v2-distance (:entity/position @player-eid)
                                         (:entity/position @mouseover-eid))
                            (:entity/click-distance-tiles @player-eid))}]

      :else
      (if-let [skill-id (get-selected-skill)]
        (let [entity @player-eid
              skill (skill-id (:entity/skills entity))
              target-position (or (and mouseover-eid
                                       (:entity/position @mouseover-eid))
                                  world-mouse-position)
              effect-ctx {:effect/source player-eid
                          :effect/target mouseover-eid
                          :effect/target-position target-position
                          :effect/target-direction (v2-direction (:entity/position @player-eid)
                                                                 target-position)}
              state (usable-state skill entity effect-ctx)]
          (if (= state :usable)
            [:interaction-state.skill/usable [skill effect-ctx]]
            [:interaction-state.skill/not-usable state]))
        [:interaction-state/no-skill-selected]))))

(defn handle-player-input [player-eid interaction-state inventory-visible? tx-event-txs generate-id! create-timer*]
  (case (:state (:entity/fsm @player-eid))
    :player-idle
    (if-let [move-v (movement-vector)]
      (tx-event-txs player-eid :movement-input move-v)
      (when (button-just-pressed? (input) buttons-left)
        (interaction-state->txs interaction-state inventory-visible? player-eid generate-id! create-timer* tx-event-txs)))

    :player-moving
    (if-let [move-v (movement-vector)]
      [[:tx/swap player-eid assoc :player-moving {:direction move-v
                                                  :speed (or (get-value (:entity/stats @player-eid) :stats/movement-speed)
                                                             0)}]]
      (tx-event-txs player-eid :no-movement-input))
    nil))

(defn message-counter-update! [player-message message-duration-seconds delta-time]
  (when (:text @player-message)
    (swap! player-message update :counter + delta-time)
    (when (>= (:counter @player-message) message-duration-seconds)
      (reset! player-message nil))))

(defn update-mouseover-eid!* [render-z-order line-of-sight? grid player-eid mouseover-eid mouseover-actor world-mouse-position]
  (let [old-mouseover-eid @mouseover-eid
        new-eid (if mouseover-actor
                  nil
                  (let [player @(player-eid)
                        hits (remove #(= (:entity/z-order @%) :z-order/effect)
                                     (point->entities @grid world-mouse-position))]
                    (->> hits
                         (sort-by #((:entity/z-order @%) render-z-order) <)
                         reverse
                         (filter #(line-of-sight? player @%))
                         first)))]
    (when old-mouseover-eid
      (swap! old-mouseover-eid dissoc :entity/mouseover?))
    (when new-eid
      (swap! new-eid assoc :entity/mouseover? true))
    (reset! mouseover-eid new-eid)))

(defn game-menus [show-tile-grid?
                  show-cell-entities?
                  show-cell-occupied?
                  show-body-bounds?
                  show-potential-field-colors?
                  show-potential-field-colors?
                  controls-info]
  [{:label "Debug"
    :items [{:label "Toggle show-tile-grid?"
             :on-click #(swap! show-tile-grid? not)}
            {:label "Toggle show-cell-entities?"
             :on-click #(swap! show-cell-entities? not)}
            {:label "Toggle show-cell-occupied?"
             :on-click #(swap! show-cell-occupied? not)}
            {:label "Toggle show-body-bounds?"
             :on-click #(swap! show-body-bounds? not)}
            {:label "Potential field colors: off"
             :on-click #(reset! show-potential-field-colors? nil)}
            {:label "Potential field colors: :good"
             :on-click #(reset! show-potential-field-colors? :good)}
            {:label "Potential field colors: :evil"
             :on-click #(reset! show-potential-field-colors? :evil)}]}
   {:label "Help"
    :items [{:label controls-info}]}])

(defn when-not-paused-updates!* 
  [paused? 
   max-delta
   tick-main-timer!
   factions-iterations
   grid
   potential-field-cache
   active-entities
   delta-time
   entity-tick-txs]
  (when-not @paused?
    (let [delta-time (min delta-time max-delta)]
      (tick-main-timer! delta-time)
      (doseq [[faction max-iterations] factions-iterations]
        (pf-update! @grid
                 potential-field-cache
                 faction
                 @active-entities
                 max-iterations))
      (mapcat (fn [eid] 
                (entity-tick-txs eid delta-time))
              @active-entities))))

(defn game-update-labels* [timer-info mouseover-eid paused? ui-mouse-info-text unproject-viewport camera-zoom] 
  [{:label "elapsed-time"
    :update-fn timer-info
    :icon "images/clock.png"}
   {:label "FPS"
    :update-fn (fn [] 
                 (frames-per-second (graphics)))
    :icon "images/fps.png"}
   {:label "Mouseover-entity id"
    :update-fn (fn []
                 (when-let [entity (and @mouseover-eid @@mouseover-eid)]
                   (:entity/id entity)))
    :icon "images/mouseover.png"}
   {:label "paused?"
    :update-fn (fn [] @paused?)}
   {:label "GUI"
    :update-fn ui-mouse-info-text}
   {:label "World"
    :update-fn (fn []
                 (mapv int (unproject-viewport (get-input-position))))}
   {:label "Zoom"
    :update-fn camera-zoom 
    :icon "images/zoom.png"}])

(defn round-n [^double x n]
  (let [z (math/pow 10 n)]
    (float
     (/
      (math/round (* x z))
      z))))
(defn readable [^double x]
  {:pre [(number? x)]}
  (if (or
       (> x 5)
       (nearly-equal? x (int x) 0.001))
    (int x)
    (round-n x 2)))

(defn line-of-sight?
  [raycaster source target]
  (not (raycaster-blocked? raycaster
                           (:entity/position source)
                           (:entity/position target))))

(defn draw-component**
  [k v entity
   draw-text!
   draw-tx-rg!
   draw-line!
   with-line-width!
   draw-ellipse!
   filled-rect!
   get-unit-scale
   draw-filled-circle!
   draw-sector!
   draw-circle!
   player-entity
   active-entities
   line-of-sight?
   timer-ratio
   active-skill-radius]
  (case k
    :entity/clickable
    (clickable-draw v entity draw-text!)
    :entity/animation
    (animation-draw v entity draw-tx-rg!)
    :entity/image
    (image-draw v entity draw-tx-rg!)
    :entity/line-render
    (line-render-draw v entity draw-line! with-line-width!)
    :entity/mouseover?
    (mouseover?-draw entity draw-ellipse! with-line-width! player-entity)
    :entity/stats
    (stats-draw entity filled-rect! get-unit-scale)
    :entity/string-effect
    (string-effect-draw v entity draw-text! get-unit-scale)
    :entity/temp-modifier
    (temp-modifier-draw entity draw-filled-circle!)
    :active-skill
    (active-skill-draw v entity
                       draw-filled-circle!
                       draw-sector!
                       draw-tx-rg!
                       draw-line!
                       active-entities
                       line-of-sight?
                       timer-ratio
                       active-skill-radius)
    :npc-sleeping
    (npc-sleeping-draw entity draw-text!)
    :stunned
    (stunned-draw entity draw-circle!)))

(def active-skill-radius (let [tile-size 48
                               image-width 32]
                           (/ (/ image-width tile-size) 2)))

(def game-schemas (-> "schema.edn" io/resource slurp edn/read-string))
(def game-db (create-db game-schemas (-> "properties.edn" io/resource slurp edn/read-string)))

(def k->info-fn {:creature/level (fn [v]
                                   (str "Level: " v))
                 :entity/stats (fn [entity-stats]
                                 (stats-format-text entity-stats))
                 :effects.target/convert (fn [_]
                                           "Converts target to your side.")
                 :effects.target/damage (fn [{[min max] :damage/min-max}]
                                          (str min "-" max " damage"))
                 :effects.target/kill (fn [_]
                                        "Kills target")
                 :effects.target/melee-damage (fn [_]
                                                "Damage based on entity strength.")
                 :effects.target/spiderweb (fn [_]
                                             "Spiderweb slows 50% for 5 seconds.")
                 :effects.target/stun (fn [duration]
                                        (str "Stuns for " (readable duration) " seconds"))
                 :effects/spawn (fn [{:keys [property/pretty-name]}]
                                  (str "Spawns a " pretty-name))
                 :effects/target-all (fn [_]
                                       "All visible targets")
                 :entity/faction (fn [faction]
                                   (str "Faction: " (name faction)))
                 :entity/fsm (fn [fsm]
                               (str "State: " (name (:state fsm))))
                 :stats/modifiers (fn [mods]
                                    (mods-format-text mods))
                 :entity/skills (fn [skills]
                                  (when (seq skills)
                                    (str "Skills: " (str/join "," (map name (keys skills))))))
                 :entity/species (fn [species]
                                   (str "Creature - " (str/capitalize (name species))))
                 :projectile/piercing? (fn [_]
                                         "Piercing")
                 :property/pretty-name (fn [v]
                                         v)
                 :skill/action-time (fn [v]
                                      (str "Action-Time: " (readable v) " seconds"))
                 :skill/action-time-modifier-key (fn [v]
                                                   (case v
                                                     :stats/cast-speed "Spell"
                                                     :stats/attack-speed "Attack"))
                 :skill/cooldown (fn [v]
                                   (str "Cooldown: " (readable v) " seconds"))
                 :skill/cost (fn [v]
                               (str "Cost: " v " Mana"))
                 :maxrange (fn [v]
                             (str "Range: " v " Meters."))})

(def k-order-index (zipmap [:property/pretty-name
                            :skill/action-time-modifier-key
                            :skill/action-time
                            :skill/cooldown
                            :skill/cost
                            :skill/effects
                            :entity/species
                            :creature/level
                            :entity/stats
                            :entity/delete-after-duration
                            :projectile/piercing?
                            :entity/projectile-collision
                            :maxrange
                            :entity-effects]
                           (range)))

(def k->colors {:property/pretty-name "PRETTY_NAME"
                :stats/modifiers "CYAN"
                :maxrange "LIGHT_GRAY"
                :creature/level "GRAY"
                :projectile/piercing? "LIME"
                :skill/action-time-modifier-key "VIOLET"
                :skill/action-time "GOLD"
                :skill/cooldown "SKY"
                :skill/cost "CYAN"
                :entity/delete-after-duration "LIGHT_GRAY"
                :entity/faction "SLATE"
                :entity/fsm "YELLOW"
                :entity/species "LIGHT_GRAY"
                :entity/temp-modifier "LIGHT_GRAY"})

(defn info-text [entity timer-ratio-txt]
  (let [component-info (fn [[k v]]
                         (let [s (case k
                                   :entity/delete-after-duration
                                   (str "Remaining: " (timer-ratio-txt v))

                                   :entity/temp-modifier
                                   (str "Spiderweb - remaining: " (timer-ratio-txt (:counter v)))

                                   :skill/cooling-down?
                                   (str "Cooldown: " (timer-ratio-txt (:counter v)))

                                   (when-let [info-fn (k->info-fn k)]
                                     (str (info-fn v))))]
                           (if-let [color (k->colors k)]
                             (str "[" color "]" s "[]")
                             s)))]
    (->> entity
         (sort-by (fn [[k _]] (get k-order-index k Integer/MAX_VALUE)))
         (keep (fn [{k 0 v 1 :as component}]
                 (str (try (component-info component)
                           (catch Throwable _t
                             (str "*info-error* " k)))
                      (when (map? v)
                        (str "\n" (info-text v timer-ratio-txt))))))
         (str/join "\n")
         remove-newlines)))

(def slot->y-sprite-idx #:inventory.slot {:weapon 0
                                          :shield 1
                                          :rings 2
                                          :necklace 3
                                          :helm 4
                                          :cloak 5
                                          :chest 6
                                          :leg 7
                                          :glove 8
                                          :boot 9
                                          :bag 10})

(def pausing? true)

(def state->pause-game? {:active-skill false
                         :stunned false
                         :player-moving false
                         :player-idle true
                         :player-dead true})

(def controls {:zoom-in keys-minus
               :zoom-out keys-equals
               :unpause-once keys-p
               :unpause-continously keys-space
               :close-windows-key keys-escape
               :toggle-inventory keys-i
               :toggle-entity-info keys-e})

(def controls-info (str/join "\n"
                             ["[W][A][S][D] - Move"
                              "[ESCAPE] - Close windows"
                              "[I] - Inventory window"
                              "[E] - Entity Info window"
                              "[-]/[=] - Zoom"
                              "[P]/[SPACE] - Unpause"
                              "Leftmouse click - use skill/drop item on cursor"]))

(defn build-values [property]
  (reduce (fn [m k]
            (assoc m k
                   (try (let [v (k m)]
                          (case (first (get game-schemas k))
                            :s/map
                            (build-values v)

                            :s/one-to-many
                            (set (map (fn [property-id]
                                        (build-values (safe-get game-db property-id)))
                                      v))

                            :s/one-to-one
                            (build-values (safe-get game-db v))

                            v))
                        (catch Throwable t
                          (throw (ex-info " " {:k k
                                               :v (k m)} t))))))
          property
          (keys property)))

(defn build-property [property-id]
  (build-values (safe-get game-db property-id)))

(def z-orders [:z-order/on-ground
               :z-order/ground
               :z-order/flying
               :z-order/effect])

(def minimum-size 0.39)
(def max-delta 0.04)
(def max-speed (/ minimum-size max-delta))

(def fsms {:npc (fsm/fsm-inc
                  [[:npc-sleeping
                    :kill -> :npc-dead
                    :stun -> :stunned
                    :alert -> :npc-idle]
                   [:npc-idle
                    :kill -> :npc-dead
                    :stun -> :stunned
                    :start-action -> :active-skill
                    :movement-direction -> :npc-moving]
                   [:npc-moving
                    :kill -> :npc-dead
                    :stun -> :stunned
                    :timer-finished -> :npc-idle]
                   [:active-skill
                    :kill -> :npc-dead
                    :stun -> :stunned
                    :action-done -> :npc-idle]
                   [:stunned
                    :kill -> :npc-dead
                    :effect-wears-off -> :npc-idle]
                   [:npc-dead]])
           :player (fsm/fsm-inc
                     [[:player-idle
                       :kill -> :player-dead
                       :stun -> :stunned
                       :start-action -> :active-skill
                       :movement-input -> :player-moving]
                      [:player-moving
                       :kill -> :player-dead
                       :stun -> :stunned
                       :no-movement-input -> :player-idle]
                      [:active-skill
                       :kill -> :player-dead
                       :stun -> :stunned
                       :action-done -> :player-idle]
                      [:stunned
                       :kill -> :player-dead
                       :effect-wears-off -> :player-idle]
                      [:player-dead]])})

(def inventory-cell-size 48)

(defn slot->texture-region [slot]
  (let [width 48
        height 48
        sprite-x 21
        sprite-y (+ (slot->y-sprite-idx slot) 2)
        bounds [(* sprite-x width)
                (* sprite-y height)
                width
                height]]
    {:image/file "images/items.png"
     :image/bounds bounds}))

(def factions-iterations {:good 15 :evil 5})
(def level-fn create-vampire-level)
;create-uf-caves
;create-modules-level

(def render-z-order (apply hash-map (interleave z-orders (range))))

(def render-layers [#{:entity/mouseover?
                      :stunned}
                    #{:entity/clickable
                      :entity/animation
                      :entity/image
                      :entity/line-render}
                    #{:npc-sleeping
                      :entity/temp-modifier
                      :entity/string-effect}
                    #{:entity/stats
                      :active-skill}])


(def font-params {:path "fonts/films.EXL_____.ttf"
                  :size 16
                  :quality-scaling 2
                  :use-integer-positions? false})

(def y-mana 80)
(def rahmenw 150)
(def rahmenh 26)
(def y-hp (+ y-mana rahmenh))
(def rahmen-file "images/rahmen.png")
(def hpcontent-file "images/hp.png")
(def manacontent-file "images/mana.png")

(def world-unit-scale (/ 48))

(def elapsed-time (atom 0))

(defn create-timer* [duration]
  (timer-create duration @elapsed-time))

(defn timer-info [] 
  (str (readable @elapsed-time) " seconds"))

(defn timer-ratio [timer]
  (timer-ratio* timer @elapsed-time))

(defn timer-ratio-txt [timer]
  (str (readable (timer-ratio timer)) "/1"))

(defn tick-main-timer! [delta-time]
  (swap! elapsed-time + delta-time))

(defn timer-stopped*? [timer]
  (timer-stopped? timer @elapsed-time))

(def id-counter (atom 0))

(defn generate-id!* []
  (swap! id-counter inc))

(def raycaster (atom nil))
(def init-raycaster! #(reset! raycaster (create-raycaster %)))

(defn create-entity-state [[k v] entity]
  ((safe-get (safe-get entity-states k) :create) v entity create-timer*))

(defn entity-state-exit!* [eid old-state-obj]
  (entity-state-exit! eid old-state-obj create-timer* generate-id!*))

(defn tx-event-txs [& params]
  (apply tx-event-txs* create-entity-state entity-state-exit!* params))

(defn kill-txs [eid]
  (kill-txs* tx-event-txs eid))

(defn line-of-sight?* [source target]
  (line-of-sight? @raycaster source target))

(defn ray-blocked?* [start end]
  (raycaster-blocked? @raycaster start end))

(def active-entities (atom nil))

(def affected-targets* (fn [entity]
                         (affected-targets @active-entities line-of-sight?* entity)))

(def mk-effect-txs (fn foo** [effect-ctx effects]
                     (effects->txs foo** effect-ctx effects game-db fsms generate-id!* create-timer* tx-event-txs kill-txs affected-targets*)))

(def choose-skill* (fn [& params]
                    (apply choose-skill ray-blocked?* params)))

(def grid (atom nil))

(def entity-ids (atom {}))
(def player-id (atom nil))
(def player-eid (fn []
                  (let [eid (get @entity-ids @player-id)]
                    (assert eid (str "player id not in entity-ids: " @player-id))
                    eid)))
(def mouseover-eid (atom nil))
(def player-message (atom nil))
(def message-duration-seconds 0.5)
(def paused? (atom false))
(def explored-tile-corners (atom nil))
(def tiled-map* (atom nil))
(def content-grid (atom nil))

(def potential-field-cache (atom nil))
(def entity-tick-txs (fn [eid delta-time]
                       (mapcat (fn [component]
                                 (tick-component-txs component 
                                                     eid 
                                                     delta-time 
                                                     timer-stopped*? 
                                                     @grid 
                                                     tx-event-txs 
                                                     mk-effect-txs
                                                     max-speed
                                                     create-timer*
                                                     choose-skill*
                                                     line-of-sight?*)) 
                               @eid)))

(def show-potential-field-colors? (atom nil))
(def show-cell-entities? (atom false))
(def show-cell-occupied? (atom false))
(def show-body-bounds? (atom false))
(def show-tile-grid? (atom false))
(def game-menus (game-menus show-tile-grid?
                            show-cell-entities?
                            show-cell-occupied?
                            show-body-bounds?
                            show-potential-field-colors?
                            show-potential-field-colors?
                            controls-info))
(def ^:dynamic *default-font*)
(def ^:dynamic *shape-drawer-texture*)
(def ^:dynamic *shape-drawer*)

(def unit-scale (atom 1))

(def get-unit-scale (fn [] @unit-scale))

(def filled-rect! (fn [& params]
                    (apply filled-rectangle! *shape-drawer* params)))
(def draw-rect! (fn [x y w h color]
                  (rectangle! *shape-drawer* x y w h color)))
(def draw-line! (fn [from to color]
                  (line! *shape-drawer* from to color)))
(def draw-ellipse! (fn [position radius-x radius-y color]
                     (ellipse! *shape-drawer* position radius-x radius-y color)))
(def draw-circle! (fn [position radius color]
                    (circle! *shape-drawer* position radius color)))
(def draw-filled-circle! (fn [position radius color]
                           (filled-circle! *shape-drawer* position radius color)))
(def draw-sector! (fn [center radius start-radians radians color]
                    (sector! *shape-drawer* center radius start-radians radians color)))
(def with-line-width! (fn [width f]
                        (with-line-width *shape-drawer* width f)))

(def ^:dynamic *skin*)
(def ^:dynamic *sounds*)

(def play-sound! (fn [sound-name]
                   (play! (safe-get *sounds* sound-name))))

(def ^:dynamic *stage-viewport*)

(defn ui-viewport-width []
  (world-width *stage-viewport*))

(defn ui-viewport-height []
  (world-height *stage-viewport*))

(defn ui-viewport-mouse-position []
  (unproject *stage-viewport* (get-input-position)))

(def ui-mouse-info-text (fn []
                          (mapv int (unproject *stage-viewport* (get-input-position)))))

(def ^:dynamic *stage*)

(def show-modal! (fn [opts] (show-modal!* *skin* *stage* opts)))

(def get-selected-skill #(-> (get-root *stage*)
                             (find-actor "moon.ui.action-bar")
                             selected-skill))

(def close-windows! #(close-windows!* *stage*))

(def toggle-inventory-visible! #(toggle-inventory-visible!* *stage*))

(def inventory-visible? #(-> (get-root *stage*)
                             (find-actor "moon.ui.windows.inventory")
                             visible?))

(def inventory-window-remove-item! (fn [cell] 
                                     (-> (get-root *stage*)
                                         (find-actor "moon.ui.windows.inventory")
                                         (inventory-window-remove-item!* cell))))

(def toggle-entity-info! #(toggle-entity-info!* *stage*))

(def get-mouseover-actor #(let [[x y] (ui-viewport-mouse-position)]
                                    (stage-hit *stage* x y)))

(def mouseover-actor-info #(if-let [actor (get-mouseover-actor)]
                             (mouseover-actor-info* actor)
                             nil))

(def ^:dynamic *cursors*)

(def ^:dynamic *viewport*)

(def world-mouse-position #(unproject *viewport* (get-input-position)))

(defn spawn-entity! [entity]
  (let [{:entity/keys [position width height collides? z-order rotation-angle]} entity
        id (:entity/id entity)
        eid (atom entity)]
    (assert (number? id))
    (assert (not (contains? @entity-ids id)))
    (assert position)
    (assert width)
    (assert height)
    (assert (>= width  (if collides? minimum-size 0)))
    (assert (>= height (if collides? minimum-size 0)))
    (assert (or (boolean? collides?) (nil? collides?)))
    (assert ((set z-orders) z-order))
    (assert (or (nil? rotation-angle)
                (<= 0 rotation-angle 360)))
    (swap! entity-ids assoc id eid)
    (assert (:entity/position @eid))
    (update-entity! @content-grid eid)
    (assert (:entity/position @eid))
    (when (:entity/collides? @eid)
      (assert (valid-position? @grid @eid id)))
    (set-touched-cells! @grid eid)
    (when (:entity/collides? @eid)
      (set-occupied-cells! @grid eid))
    eid))

(defn update-entity-position! [eid]
  (update-entity! @content-grid eid)
  (remove-from-touched-cells! @grid eid)
  (set-touched-cells! @grid eid)
  (when (:entity/collides? @eid)
    (remove-from-occupied-cells! @grid eid)
    (set-occupied-cells! @grid eid)))

(defn remove-entity!* [eid]
  (swap! entity-ids dissoc (:entity/id @eid))
  (remove-entity! @content-grid eid)
  (remove-from-touched-cells! @grid eid)
  (when (:entity/collides? @eid)
    (remove-from-occupied-cells! @grid eid)))

(defn show-player-message! [message]
  (reset! player-message {:text message :counter 0}))

(def draw-cell-rect! (fn [x y mouseover? cell]
                       (rectangle! *shape-drawer* x y inventory-cell-size inventory-cell-size [0.5 0.5 0.5 1])
                       (let [player-entity @(player-eid)]
                         (when (and mouseover? (:entity/item-on-cursor player-entity))
                           (let [item (:entity/item-on-cursor player-entity)
                                 color (if (valid-slot? cell item)
                                         [0 0.6 0 0.8]
                                         [0.6 0 0 0.8])]
                             (filled-rectangle! *shape-drawer* (inc x) (inc y) (- inventory-cell-size 2) (- inventory-cell-size 2) color))))))

(def unproject-viewport #(unproject *viewport* %))

(def camera-zoom (fn [] (zoom (vp-camera *viewport*))))

(def game-update-labels (fn []
                          (game-update-labels* timer-info mouseover-eid paused? ui-mouse-info-text unproject-viewport camera-zoom)))


(defn create! []
  (colors! "PRETTY_NAME" [0.84 0.8 0.52 1])
  (set! (.initialTime (TooltipManager/getInstance)) 0)
  (set! *default-font* (create-default-font! font-params))
  (set! *shape-drawer-texture* (white-pixel-texture))
  (set! *skin* (create-skin! (internal (files) "skin/uiskin.json")))
  (set! *sounds* (into {} 
                       (for [path (-> "sounds.edn" io/resource slurp edn/read-string)] 
                         [path (new-sound (audio) (internal (files) path))])))
  (set! *stage-viewport* (fit-viewport 1440 900))
  (set! *cursors* (update-vals (-> "cursors.edn" io/resource slurp edn/read-string)
                               (fn [[path [hotspot-x hotspot-y]]]
                                 (let [pixmap (pixmap (internal (files) path))
                                       cursor (new-cursor (graphics) pixmap hotspot-x hotspot-y)]
                                   (dispose! pixmap)
                                   cursor))))
  (set! *viewport* (create-viewport! 1440 900 world-unit-scale))
  (let [batch (sprite-batch)
        _ (set! *shape-drawer* (ShapeDrawer. batch (texture-region *shape-drawer-texture* 1 0 1 1)))
        _ (set! *stage* (stage *stage-viewport* batch))
        draw-text! (fn [opts]
                     (draw-text!* batch
                                  *default-font*
                                  @unit-scale
                                  opts))
        player-message-actor (actor
                               {:act! (fn [_this _delta])
                                :draw! (fn [_this _batch _parent-alpha]
                                         (when-let [text (:text @player-message)]
                                           (draw-text! {:x (/ (ui-viewport-width) 2)
                                                        :y (+ (/ (ui-viewport-height) 2) 200)
                                                        :text text
                                                        :scale 2.5
                                                        :up? true})))})
        textures (create-textures #(internal (files) %)
                                  {:folder "resources/"
                                   :extensions #{"png" "bmp"}}))
        image->texture-region #(get-texture-region textures %)
        item-on-cursor-actor (actor 
                               {:act! (fn [_this _delta])
                                :draw! (fn [_this _batch _parent-alpha]
                                         (when-let [item (:entity/item-on-cursor @(player-eid))]
                                           (draw-texture-region! batch
                                                                 (get-unit-scale)
                                                                 (image->texture-region (:entity/image item))
                                                                 (ui-viewport-mouse-position)
                                                                 {:center? true})))})
        info-window* (create-info-window 
                       {:title "Entity Info"
                        :actor-name "moon.ui.windows.entity-info"
                        :visible? false
                        :position [(ui-viewport-width) 0]
                        :set-label-text! (fn []
                                           (if-let [eid @mouseover-eid]
                                             (info-text (apply dissoc @eid [:entity/skills
                                                                            :entity/faction
                                                                            :active-skill])
                                                        timer-ratio-txt)
                                             ""))
                        :skin *skin*})

        actionbar-add-skill! (fn [skill-id image tooltip-text]
                               (-> (get-root *stage*)
                                   (find-actor "moon.ui.action-bar")
                                   (add-skill! {:skill-id skill-id
                                                :texture-region (image->texture-region image)
                                                :tooltip-text tooltip-text}
                                               *skin*)))

        inventory-window-set-item! (fn [cell item]
                                     (-> (get-root *stage*)
                                         (find-actor "moon.ui.windows.inventory")
                                         (set-item!* cell
                                                     {:texture-region (image->texture-region (:entity/image item))
                                                      :tooltip-text (item-info-text item)}
                                                     *skin*)))

        k->txs {
                :tx/swap swap!
                :tx/spawn-entity spawn-entity!
                :tx/update-position update-entity-position!
                :tx/remove-entity remove-entity!*
                :tx/modal show-modal!
                :tx/set-item inventory-window-set-item!
                :tx/sound play-sound! 
                :tx/remove-item inventory-window-remove-item!
                :tx/toggle-inventory-visible toggle-inventory-visible!
                :tx/show-message show-player-message!
                :tx/set-skill actionbar-add-skill!
                }

        handle-txs! (fn [txs]
                      (doseq [[k & params] txs]
                        (try (apply (safe-get k->txs k) params)
                             (catch Throwable t
                               (throw (ex-info "handle-txs! error" 
                                               {:k k :params params}
                                               t))))))

        on-click-cell (fn [_event cell]
                        (handle-txs! (handle-clicked-inventory-cell (player-eid) cell)))

        slot->texture-region* (fn [slot] (image->texture-region (slot->texture-region slot)))

        slot->drawable (fn [slot]
                         (doto (texture-region-drawable (slot->texture-region* slot))
                           (set-min-size! inventory-cell-size inventory-cell-size)
                           (tint! [1 1 1 0.4])))

        ->inventory-cell (fn [slot & {:keys [position]}]
                           (let [cell [slot (or position [0 0])]
                                 background-drawable (slot->drawable slot)]
                             (inv-window-cell
                               [(inventory-window-cell-highlight-widget cell draw-cell-rect!)
                                (inventory-window-cell-image-widget background-drawable inventory-cell-size)]
                               "inventory-cell"
                               cell
                               on-click-cell)))

        inventory-cell-table (build-inventory-cell-table
                               (concat [[nil
                                         nil
                                         (->inventory-cell :inventory.slot/helm)
                                         (->inventory-cell :inventory.slot/necklace)]
                                        [nil
                                         (->inventory-cell :inventory.slot/weapon)
                                         (->inventory-cell :inventory.slot/chest)
                                         (->inventory-cell :inventory.slot/cloak)
                                         (->inventory-cell :inventory.slot/shield)]
                                        [nil
                                         nil
                                         (->inventory-cell :inventory.slot/leg)]
                                        [nil
                                         (->inventory-cell :inventory.slot/glove)
                                         (->inventory-cell :inventory.slot/rings :position [0 0])
                                         (->inventory-cell :inventory.slot/rings :position [1 0])
                                         (->inventory-cell :inventory.slot/boot)]]
                                       (for [y (range 4)]
                                         (for [x (range 6)]
                                           (->inventory-cell :inventory.slot/bag :position [x y]))))
                               "inventory-cell-table")
        ui-windows (doto (group)
                     (add-actors! [info-window*
                                   (build-inventory-window inventory-cell-table
                                                           {:skin *skin*
                                                            :position [(ui-viewport-width) (ui-viewport-height)]
                                                            :title "Inventory"
                                                            :pad 4
                                                            :name "moon.ui.windows.inventory"
                                                            :visible? false})])
                     (set-name! "moon.ui.windows"))
        draw-bar! (fn [rahmenw rahmenh rahmen-file default-font image->texture-region get-unit-scale batch x y content-file minmaxval name]
                    (draw-texture-region! batch
                                          (get-unit-scale)
                                          (image->texture-region {:image/file rahmen-file})
                                          [x y])
                    (draw-texture-region! batch
                                          (get-unit-scale)
                                          (image->texture-region
                                            {:image/file content-file
                                             :image/bounds [0 0 (* rahmenw (val-max-ratio minmaxval)) rahmenh]})
                                          [x y])
                    (draw-text!* batch
                                 default-font
                                 (get-unit-scale)
                                 {:text (str (readable (minmaxval 0))
                                             "/"
                                             (minmaxval 1)
                                             " "
                                             name)
                                  :x (+ x 75)
                                  :y (+ y 2)
                                  :up? true}))
        hp-mana-bars (actor
                       {:act!
                        (fn [_this _delta])
                        :draw!
                        (fn [_this batch _parent-alpha]
                          (let [stats (:entity/stats @(player-eid))
                                bar-x (- (/ (ui-viewport-width) 2) (/ rahmenw 2))]
                            (draw-bar! rahmenw 
                                       rahmenh 
                                       rahmen-file 
                                       *default-font* 
                                       image->texture-region 
                                       get-unit-scale 
                                       batch 
                                       bar-x 
                                       y-hp 
                                       hpcontent-file 
                                       (get-hitpoints stats) 
                                       "HP")
                            (draw-bar! rahmenw 
                                       rahmenh 
                                       rahmen-file 
                                       *default-font* 
                                       image->texture-region 
                                       get-unit-scale 
                                       batch 
                                       bar-x 
                                       y-mana 
                                       manacontent-file 
                                       (get-mana stats)
                                       "MP")))})
        update-labels (map (fn [item]
                             (if (:icon item)
                               (update item :icon #(get textures %))
                               item))
                           (game-update-labels))
        dev-menu (let [table (->Table)]
                   (doto (add-cell! table (main-table *skin* game-menus update-labels))
                     (expand-x!)
                     (fill-x!)
                     (colspan! 1))
                   (row! table)
                   (doto (add-cell! table (doto (->Label "" *skin*)
                                            (set-touchable! :touchable/disabled)))
                     (expand!)
                     (fill-x!)
                     (fill-y!))
                   (row! table)
                   (doto table
                     (pack!)
                     (set-fill-parent! true)))
        ]
    (doseq [actor [(create-action-bar) 
                   dev-menu
                   hp-mana-bars
                   ui-windows
                   item-on-cursor-actor
                   player-message-actor]]
      (add-actor! *stage* actor))
    (set-input-processor! (input) *stage*)
    (let [{:keys [tiled-map
                  start-position]} (let [{level-tiled-map :tiled-map
                                          level-start :start-position}
                                         (level-fn {:level/creature-properties (prepare-creature-tiles
                                                                                 (all-raw game-db :properties/creatures)
                                                                                 image->texture-region)
                                                    :textures textures})]
                                     {:tiled-map level-tiled-map
                                      :start-position level-start})]
      (reset! tiled-map* tiled-map)
      (reset! entity-ids {})
      (let [props (get-properties tiled-map)
            width (pget props "width")
            height (pget props "height")
            g (create-grid tiled-map)]
        (reset! grid g) 
        (reset! content-grid (create-content-grid width height 16))
        (reset! explored-tile-corners (mapv (fn [x] (mapv (fn [y] false)
                                                          (range height)))
                                            (range width)))
        (init-raycaster! g))
      (reset! player-id (generate-id!*))
      (let [entity (spawn-creature {:id @player-id
                                    :position (mapv (partial + 0.5) start-position)
                                    :creature-property (build-property :creatures/vampire)
                                    :components {:entity/fsm {:fsm (:player fsms)
                                                              :initial-state :player-idle}
                                                 :entity/faction :good
                                                 :entity/player? true
                                                 :entity/free-skill-points 3
                                                 :entity/clickable {:type :clickable/player}
                                                 :entity/click-distance-tiles 1.5}})]
        (handle-txs! (concat [[:tx/spawn-entity entity]]
                             (player-ui-txs #(info-text % timer-ratio-txt) entity)
                             (spawn-map-creatures build-property @tiled-map* start-position fsms generate-id!*))))

      {:dispose (fn []
                  (dispose! batch)
                  (run! dispose! (vals *cursors*))
                  (dispose! *default-font*)
                  (dispose! *shape-drawer-texture*)
                  (dispose! *skin*)
                  (run! dispose! (vals *sounds*))
                  (run! dispose! (vals textures))
                  (dispose! @tiled-map*))
       :render (fn []
                 (update-mouseover-eid!* render-z-order 
                                         line-of-sight?* 
                                         grid 
                                         player-eid 
                                         mouseover-eid 
                                         (get-mouseover-actor)
                                         (unproject *viewport* (get-input-position)))
                 (reset! active-entities (active-entities* @content-grid @(player-eid)))
                 (set-camera-position!* *viewport* (:entity/position @(player-eid)))
                 (let [player-eid (player-eid)
                       mouseover-eid @mouseover-eid
                       interaction-state (create-interaction-state (mouseover-actor-info) 
                                                                   (world-mouse-position) 
                                                                   get-selected-skill
                                                                   player-eid
                                                                   mouseover-eid)
                       cursor-key (get-cursor-key player-eid interaction-state)
                       txs (handle-player-input player-eid
                                                interaction-state
                                                inventory-visible?
                                                tx-event-txs
                                                generate-id!*
                                                create-timer*)]
                   (set-cursor! (graphics) (safe-get *cursors* cursor-key))
                   (handle-txs! txs))
                 (reset! paused?
                         (or #_error
                             (and pausing?
                                  (state->pause-game? (:state (:entity/fsm @(player-eid))))
                                  (not (or (key-just-pressed? (input) (:unpause-once controls))
                                           (key-pressed? (input) (:unpause-continously controls)))))))
                 (handle-txs! (when-not-paused-updates!* paused?
                                                         max-delta
                                                         tick-main-timer!
                                                         factions-iterations
                                                         grid
                                                         potential-field-cache
                                                         active-entities
                                                         (get-delta-time (graphics))
                                                         entity-tick-txs))
                 (handle-txs! (destroy-entities game-db entity-ids generate-id!*))
                 (doseq [[k f] {(:zoom-in controls) (fn []
                                                      (let [camera (vp-camera *viewport*)]
                                                        (set-zoom! camera (max 0.1 (+ (zoom camera) 0.025)))
                                                        (update! camera)))
                                (:zoom-out controls) (fn []
                                                       (let [camera (vp-camera *viewport*)]
                                                         (set-zoom! camera (max 0.1 (+ (zoom camera) -0.025)))
                                                         (update! camera)))}]
                   (when (key-pressed? (input) k)
                     (f)))
                 (doseq [[k f] {(:close-windows-key controls) close-windows!
                                (:toggle-inventory controls) toggle-inventory-visible!
                                (:toggle-entity-info controls) toggle-entity-info!}]
                   (when (key-just-pressed? (input) k)
                     (f)))
                 (message-counter-update! player-message message-duration-seconds (get-delta-time (graphics)))
                 (act! *stage*)
                 (clear! 0 0 0 0)
                 (set-projection-matrix! batch (combined (vp-camera *viewport*)))
                 (set-color! batch 1 1 1 1); hotfix for tooltips they set the color every creature flashes 
                 (begin batch)
                 (draw-tiled-map! @tiled-map*
                                  batch
                                  (camera-view-bounds (vp-camera *viewport*))
                                  (tile-color-setter*
                                    {:ray-blocked? ray-blocked?*
                                     :explored-tile-corners explored-tile-corners
                                     :light-position (let [pos (position (vp-camera *viewport*))]
                                                       [(vec3-x pos) (vec3-y pos) (vec3-z pos)])
                                     :see-all-tiles? false
                                     :explored-tile-color [0.5 0.5 0.5 1]
                                     :visible-tile-color [1 1 1 1]
                                     :invisible-tile-color [0 0 0 1]})
                                  world-unit-scale)
                 (with-line-width! world-unit-scale
                   #(do (reset! unit-scale world-unit-scale)
                        (let [{:keys [draw-line!
                                      filled-rect!
                                      draw-rect!
                                      draw-tx-rg!
                                      with-line-width!
                                      draw-ellipse!
                                      get-unit-scale
                                      draw-filled-circle!
                                      draw-sector!
                                      draw-circle!
                                      world-mouse-position]} {
                                                              :draw-line! draw-line!
                                                              :filled-rect! filled-rect!
                                                              :draw-rect! draw-rect!
                                                              :draw-tx-rg! (fn [image position opts]
                                                                             (draw-texture-region! batch
                                                                                                   @unit-scale
                                                                                                   (image->texture-region image)
                                                                                                   position
                                                                                                   opts))
                                                              :with-line-width! with-line-width!
                                                              :draw-ellipse! draw-ellipse!
                                                              :get-unit-scale get-unit-scale
                                                              :draw-filled-circle! draw-filled-circle!
                                                              :draw-sector! draw-sector!
                                                              :draw-circle! draw-circle!
                                                              :world-mouse-position world-mouse-position
                                                              }
                              viewport *viewport*]
                          (when @show-tile-grid?
                            (draw-tile-grid draw-line! viewport))
                          (draw-cell-debug factions-iterations
                                           filled-rect!
                                           viewport
                                           @show-cell-entities?
                                           @show-cell-occupied?
                                           @show-potential-field-colors?
                                           @grid)
                          (draw-entities! (fn [k v entity]
                                            (draw-component** k v entity
                                                              draw-text!
                                                              draw-tx-rg!
                                                              draw-line!
                                                              with-line-width!
                                                              draw-ellipse!
                                                              filled-rect!
                                                              get-unit-scale
                                                              draw-filled-circle!
                                                              draw-sector!
                                                              draw-circle!
                                                              @(player-eid)
                                                              @active-entities
                                                              line-of-sight?*
                                                              timer-ratio
                                                              active-skill-radius))
                                          draw-rect!
                                          line-of-sight?*
                                          @active-entities
                                          @(player-eid)
                                          @show-body-bounds?
                                          render-z-order
                                          render-layers)
                          (highlight-mouseover-tile draw-rect! (world-mouse-position) @grid))
                        (reset! unit-scale 1)))
                 (end batch)
                 (stage-draw! *stage*))
       :resize (fn [width height]
                 (vp-update! *stage-viewport* width height true)
                 (vp-update! *viewport* width height false))})))

(defn game! []
  (binding [*default-font* nil
            *shape-drawer-texture* nil
            *shape-drawer* nil
            *skin* nil
            *sounds* nil
            *stage-viewport* nil
            *stage* nil
            *cursors* nil
            *viewport* nil]
    (let [state (atom nil)]
      (application {:create! (fn [] 
                               (reset! state (create!)))
                    :dispose! (fn []
                                ((:dispose @state)))
                    :render!  (fn []
                                ((:render @state)))
                    :resize!  (fn [width height]
                                ((:resize @state) width height))
                    :pause! (fn [])
                    :resume! (fn [])
                    :title "Moon"
                    :width 1440 
                    :height 900 
                    :fps 60}))))

(defn map-form-k->properties
  "Given a map schema gives a map of key to key properties (like :optional)."
  [map-schema]
  (let [[_m _p & ks] map-schema]
    (into {} (for [[k m? _schema] ks]
               [k (if (map? m?) m?)]))))

(comment
 (= (map-form-k->properties
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]])
    {:foo nil,
     :bar nil,
     :baz {:optional true},
     :boz {:optional false},
     :asdf {:optional true}}))

(defn map-keys [map-schema]
  (let [[_m _p & ks] map-schema]
    (for [[k m? _schema] ks]
      k)))

(comment
 (= (map-keys
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]])
    [:foo :bar :baz :boz :asdf]))

(defn optional? [map-schema k]
  (:optional (k (map-form-k->properties map-schema))))

(comment
 (= (optional?
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]]
     :foo)
    nil)

 (= (optional?
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]]
     :baz)
    true)

 (= (optional?
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]]
     :asdf)
    true))

(defn optional-keyset [map-schema]
  (set (filter #(optional? map-schema %)
               (map-keys map-schema))))

(comment
 (= (optional-keyset
     [:map {:closed true}
      [:foo]
      [:bar]
      [:baz {:optional true}]
      [:boz {:optional false}]
      [:asdf {:optional true}]])
    #{:baz :asdf}))

(defn property-overview-rows 
  [property-type clicked-id-fn {:keys [editor/all-raw
                                       editor/get-texture-region
                                       editor/property-type->overview-table-props
                                       editor/text-tooltip
                                       editor/new-label]}]
  (let [{:keys [sort-by-fn
                extra-info-text
                columns
                image-scale]} (get property-type->overview-table-props property-type)]
    (for [row (->> (all-raw property-type)
                   (sort-by sort-by-fn)
                   (partition-all columns))]
      (for [property row]
        (let [stack (->Stack)
              texture-region (get-texture-region (or (:entity/image property)
                                                     (first (:animation/frames (:entity/animation property)))))]
          (run! #(add-actor! stack %)
                [(doto (image-button
                         (doto (texture-region-drawable texture-region)
                           (set-min-size! (* image-scale (region-width texture-region))
                                                                  (* image-scale (region-height texture-region)))))
                   (add-listener! (change-listener
                                          (fn [event actor]
                                            (clicked-id-fn actor (:property/id property)))))
                   (add-listener! (text-tooltip (binding [*print-level* 2]
                                                        (with-out-str
                                                          (pprint/pprint property))))))
                 (doto (new-label (extra-info-text property))
                   (set-touchable! :touchable/disabled))])
          stack)))))

(defn property-overview-window [property-type clicked-id-fn {:keys [editor/new-window
                                                                    editor/new-text-button] :as editor}]
  (let [window (new-window "Edit")]
    (doseq [row (property-overview-rows property-type clicked-id-fn editor)]
      (doseq [actor row]
        (add-cell! window actor))
      (row! window))
    (pack! window)
    (add-cell! (title-table window)
          (doto (new-text-button "X")
            (add-listener! (change-listener
                             (fn [_event _actor]
                               (remove! window))))))
    (set-modal! window true)
    window))

(defn scaled-image-button [texture-region scale]
  (image-button
   (doto (texture-region-drawable texture-region)
     (set-min-size! (* scale (region-width texture-region))
                                            (* scale (region-height texture-region))))))

(defn create-image-widget [image get-texture-region]
  (scaled-image-button (get-texture-region image) 2))

(defn create-animation-widget 
  [{:keys [pad columns]}]
  (let [table (->Table)]
    (pad! (cell-defaults table) pad)
    (doseq [actor columns]
      (add-cell! table actor))
    (row! table)
    (pack! table)
    table))

(defn checked? [^CheckBox check-box]
  (.isChecked check-box))

(defn- boolean-widget-value [widget]
  (checked? widget))

(defn- create-boolean-widget [checked? skin]
  (doto (CheckBox. "" (as-skin skin))
    (.setChecked checked?)))

(defn- default-widget-value [widget]
  ((user-object widget) 1))

(defn- truncate ^String [s limit]
  (if (> (count s) limit)
    (str (subs s 0 limit) "...")
    s))

(defn- create-default-widget [v skin]
  (->Label (truncate (binding [*print-level* nil]
                            (pr-str v))
                          60)
                skin))

(defn get-selected [^SelectBox select-box]
  (.getSelected select-box))

(defn- enum-widget-value [widget]
  (edn/read-string (get-selected widget)))

(defn- create-enum-widget [schema v skin]
  (doto (SelectBox. (as-skin skin))
    (.setItems ^"[Ljava.lang.Object;" (into-array (map pr-str (rest schema))))
    (.setSelected (pr-str v))))

(defn get-text
  [^TextField text-field]
  (.getText text-field))

(defn- number-widget-value [widget]
  (edn/read-string (get-text widget)))

(defn ->TextField [^String text skin]
  (TextField. text (as-skin skin)))

(defn- create-number-widget [schema v skin]
  (doto (->TextField (pr-str v) skin)
    (add-listener! (text-tooltip (str schema) skin))))

(defn- string-widget-value [widget]
  (get-text widget))

(defn- create-string-widget [schema v skin]
  (doto (->TextField (str v) skin)
    (add-listener! (text-tooltip (str schema) skin))))

(defn- val-max-widget-value [widget]
  (edn/read-string (get-text widget)))

(defn- create-val-max-widget [schema v skin]
  (doto (->TextField (pr-str v) skin)
    (add-listener! (text-tooltip (str schema) skin))))

(defn- list-sounds-table [pad rows]
  (let [table (->Table)]
    (pad! (cell-defaults table) pad)
    (doseq [columns rows]
      (doseq [actor columns]
        (add-cell! table actor))
      (row! table))
    (pack! table)
    table))

(defn- create-sound-widget [sound-names sound-name play-sound! skin stage-viewport stage-add-actor!]
  (let [table (->Table)]
    (pad! (cell-defaults table) 5)
    (letfn [(play-sound-button [sound-name]
              (doto (->TextButton "play!" skin)
                (add-listener! (change-listener
                                 (fn [event _actor]
                                   (play-sound! sound-name))))))
            (choose-sound-button [sound-name]
              (doto (->TextButton sound-name skin)
                (add-listener! (change-listener
                                 (fn [event actor]
                                   (clear-children! table)
                                   (doseq [cell (sound-columns-fn sound-name)]
                                     (add-cell! table (:actor cell)))
                                   (row! table)
                                   (remove! (first-ascendant actor Window))
                                   (pack! (first-ascendant table Window))
                                   (let [[k _] (user-object table)]
                                     (set-user-object! table [k sound-name])))))))
            (choose-sound-window []
              (let [list-table (list-sounds-table
                                 5
                                 (for [sound-name sound-names]
                                   [(choose-sound-button sound-name)
                                    (play-sound-button sound-name)]))
                    window (->Window "Choose" skin)]
                (doto (add-cell! window (scroll-pane list-table skin))
                  (width! (+ (get-width list-table) 50))
                  (height! (min (- (world-height stage-viewport) 50)
                                (get-height list-table))))
                (row! window)
                (pack! window)
                (add-cell! (title-table window)
                      (doto (->TextButton "X" skin)
                        (add-listener! (change-listener
                                         (fn [_event _actor]
                                           (remove! window))))))
                (set-modal! window true)
                window))
            (sound-columns-fn [sound-name]
              [{:actor (doto (->TextButton sound-name skin)
                         (add-listener! (change-listener
                                          (fn [_event _actor]
                                            (open-select-fn)))))}
               {:actor (play-sound-button sound-name)}])
            (open-select-fn []
              (stage-add-actor! (choose-sound-window)))]
      (doseq [cell (if sound-name
                     (sound-columns-fn sound-name)
                     [{:actor
                       (doto (->TextButton "No sound" skin)
                         (add-listener! (change-listener
                                          (fn [_event _actor]
                                            (open-select-fn)))))}])]
        (add-cell! table (:actor cell)))
      (row! table)
      table)))

(defn- one-to-one-widget-value [widget]
  (->> (children widget)
       (keep user-object)
       first))

(defn- create-one-to-one-widget [[_ property-type] property-id editor]
  (let [table (->Table)]
    (pad! (cell-defaults table) 5)
    (letfn [(add-one-to-one-rows [property-id]
              (let [redo-rows (fn [id]
                                (clear-children! table)
                                (add-one-to-one-rows id)
                                (pack! (first-ascendant table Window)))]
                (doseq [row (cond-> []
                              (not property-id) ; can even be nil?
                              (conj [{:actor (doto ((:editor/new-text-button editor) "+")
                                               (add-listener! (change-listener
                                                                (fn [event _actor]
                                                                  ((:editor/add-actor! editor)
                                                                   (property-overview-window
                                                                     property-type
                                                                     (fn [actor id]
                                                                       (remove! (first-ascendant actor Window))
                                                                       (redo-rows id))
                                                                     editor))))))}])
                              property-id
                              ; duplicated property-display-widget for a property ...
                              ; with one-to-many
                              (conj [{:actor (let [property ((:editor/get-property editor) property-id)]
                                               (doto (create-from-texture-region ((:editor/get-texture-region editor) 
                                                                            (or (:entity/image property)
                                                                                (first (:animation/frames (:entity/animation property))))))
                                                 (add-listener! ((:editor/text-tooltip editor) 
                                                                 (binding [*print-level* 2]
                                                                   (with-out-str
                                                                     (pprint/pprint property)))))
                                                 (set-user-object! property-id)))}]
                                    [{:actor (doto ((:editor/new-text-button editor) "-")
                                               (add-listener! (change-listener
                                                                (fn [event _actor]
                                                                  (redo-rows nil)))))}]))]
                  (doseq [cell row]
                    ; actor not necessary
                    (add-cell! table (:actor cell)))
                  (row! table))))]
      (add-one-to-one-rows property-id))
    table))

(defn- one-to-many-widget-value [widget]
  (->> (children widget)
       (keep user-object)
       set))

(defn- create-one-to-many-widget [[_ property-type] property-ids skin editor]
  (let [table (->Table)]
    (pad! (cell-defaults table) 5)
    (letfn [(add-one-to-many-rows [property-ids]
              (let [redo-rows (fn [property-ids]
                                (clear-children! table)
                                (add-one-to-many-rows property-ids)
                                ; editor window callback instead ? 
                                (pack! (first-ascendant table Window))
                                )]
                (doseq [row
                        [[{:actor (doto (->TextButton "+" skin)
                                    (add-listener! (change-listener
                                                     (fn [event _actor]
                                                       ((:editor/add-actor! editor)
                                                        (property-overview-window
                                                          property-type
                                                          (fn [actor id]
                                                            (remove! (first-ascendant actor Window))
                                                            (redo-rows (conj property-ids id)))
                                                          editor))))))}]
                         (for [property-id property-ids]
                           (let [property ((:editor/get-property editor) property-id)]
                             {:actor (doto (create-from-texture-region ((:editor/get-texture-region editor) 
                                                                  (or (:entity/image property)
                                                                      (first (:animation/frames (:entity/animation property))))))
                                       (add-listener! (text-tooltip (binding [*print-level* 2]
                                                                      (with-out-str
                                                                        (pprint/pprint property)))
                                                                    skin))
                                       (set-user-object! property-id))}))
                         (for [id property-ids]
                           {:actor (doto (->TextButton "-" skin)
                                     (add-listener! (change-listener
                                                      (fn [event _actor]
                                                        (redo-rows (disj property-ids id))))))})]]
                  (doseq [cell row]
                    (add-cell! table (:actor cell)))
                  (row! table))))]
      (add-one-to-many-rows property-ids))
    table))

(defn- k-label-text [k]
  (name k))

(defn- add-horiz-sep! [table colspan]
  (doto (add-cell! table nil)
    (pad-top! 2)
    (pad-bottom! 2)
    (colspan! colspan)
    (fill-x!)
    (expand-x!))
  (row! table))

(defn- add-component-window 
  [skin columns]
  (let [window (->Window "Choose" skin)]
    (pad! (cell-defaults window) 5)
    (add-cell! (title-table window)
          (doto (->TextButton "X" skin)
            (add-listener! (change-listener
                             (fn [_event _actor]
                               (remove! window))))))
    (set-modal! window true)
    (doseq [{:keys [text f]} columns]
      (add-cell! window (doto (->TextButton text skin)
                     (add-listener! (change-listener
                                      (fn [event _actor]
                                        (remove! window)
                                        (f))))))
      (row! window))
    (pack! window)
    window))

(defn- map-widget-table-create
  [{:keys [map-schema-keys
           rebuild-editor-window!
           schema
           k->widget
           k->optional?
           ks-sorted
           opt?
           widget-value
           skin
           editor
           new-default-value-widget
           map-schema-keys
           ]}]
  (let [table (doto (->Table)
                (set-name! "moon.db.schema.map.ui.widget"))
        component-row-table (fn
                              [{:keys [display-remove-component-button?
                                       k]}]
                              (let [row-table (->Table)]
                                (pad! (cell-defaults table) 2)
                                (doto (add-cell! row-table (when display-remove-component-button?
                                                        (doto (->TextButton "-" skin)
                                                          (add-listener! (change-listener
                                                                           (fn [event _actor]
                                                                             (remove! (first (filter (fn [actor]
                                                                                                       (and (user-object actor)
                                                                                                            (= k ((user-object actor) 0))))
                                                                                                     (children table))))
                                                                             (rebuild-editor-window!)))))
                                                        (->Label "." skin)))
                                  (left!))
                                (add-cell! row-table (->Label (k-label-text k) skin))
                                (row! row-table)
                                (pack! row-table)
                                row-table))
        add-component-row! (fn [opts]
                             (doto (add-cell! table (component-row-table opts))
                               (right!))
                             (doto (add-cell! table nil)
                               (pad-top! 2)
                               (pad-bottom! 2)
                               (fill-y!)
                               (expand-y!))
                             (doto (add-cell! table (:editor-widget opts))
                               (left!))
                             (row! table))
        open-add-component-window! (fn []
                                     ((:editor/add-actor! editor)
                                      (let [columns (sort (remove (set (keys (widget-value schema table)))
                                                                  map-schema-keys))
                                            columns (for [k columns]
                                                      {:text (name k)
                                                       :f (fn []
                                                            (add-component-row!
                                                              {:editor-widget (new-default-value-widget k)
                                                               :k k
                                                               :display-remove-component-button? (k->optional? k)})
                                                            (rebuild-editor-window!))})]
                                        (add-component-window skin columns))))
        colspan 3]
    (pad! (cell-defaults table) 5)
    (when opt?
      (doto (add-cell! table (doto (->TextButton "Add component" skin)
                          (add-listener! (change-listener
                                           (fn [_event _actor]
                                             (open-add-component-window!))))))
        (colspan! colspan))
      (row! table)
      (add-horiz-sep! table colspan))
    (doseq [[i k] (map-indexed vector ks-sorted)]
      (when (pos? i)
        (add-horiz-sep! table colspan))
      (add-component-row! {:editor-widget (k->widget k)
                           :k k
                           :display-remove-component-button? (k->optional? k)}))
    table))

(defn- property-editor-table [widget on-save on-delete skin]
  (let [table (->Table)]
    (pad! (cell-defaults table) 5)
    (doto (add-cell! table widget)
      (colspan! 2))
    (row! table)
    (doto (add-cell! table (doto (->TextButton "Save [LIGHT_GRAY](ENTER)[]" skin)
                        (add-listener! (change-listener
                                         (fn [event actor]
                                           (on-save actor))))))
      (center!))
    (doto (add-cell! table (doto (->TextButton "Delete" skin)
                        (add-listener! (change-listener
                                         (fn [event actor]
                                           (on-delete actor))))))
      (center!))
    (row! table)
    (pack! table)
    table))

(defn editor-application-listener 
  [editor-config]
  (let [properties-file (io/resource "properties.edn")
        schemas (-> "schema.edn" io/resource slurp edn/read-string)
        db (atom (create-db schemas (-> properties-file slurp edn/read-string)))
        editor-stage (atom nil)
        property-type->overview-table-props {:properties/audiovisuals {:columns 10
                                                                       :image-scale 2
                                                                       :sort-by-fn (comp name :property/id)
                                                                       :extra-info-text (constantly "")}
                                             :properties/creatures    {:columns 15
                                                                       :image-scale 1.5
                                                                       :sort-by-fn #(vector (:creature/level %)
                                                                                            (name (:entity/species %))
                                                                                            (name (:property/id %)))
                                                                       :extra-info-text #(str (:creature/level %))}
                                             :properties/items        {:columns 20
                                                                       :image-scale 1.1
                                                                       :sort-by-fn #(vector (name (:item/slot %))
                                                                                            (name (:property/id %)))
                                                                       :extra-info-text (constantly "")}
                                             :properties/projectiles  {:columns 16
                                                                       :image-scale 2
                                                                       :sort-by-fn (comp name :property/id)
                                                                       :extra-info-text (constantly "")}
                                             :properties/skills       {:columns 16
                                                                       :image-scale 2
                                                                       :sort-by-fn (comp name :property/id)
                                                                       :extra-info-text (constantly "")}}
        textures (atom nil)
        image->texture-region #(get-texture-region @textures %)
        skin (atom nil)
        sounds (atom nil)
        editor {:editor/all-raw
                (fn [property-type]
                  (all-raw @db property-type))
                :editor/get-property
                (fn [property-id]
                  (safe-get @db property-id))
                :editor/get-texture-region
                image->texture-region
                :editor/property-type->overview-table-props
                property-type->overview-table-props
                :editor/text-tooltip
                (fn [text]
                  (text-tooltip text @skin))
                :editor/new-label
                (fn [text]
                  (->Label text @skin))
                :editor/new-window
                (fn [title]
                  (->Window title @skin))
                :editor/new-text-button
                (fn [title]
                  (->TextButton title @skin))
                :editor/get-viewport
                #(get-viewport @editor-stage)
                :editor/add-actor!
                #(add-actor! @editor-stage %)
                :editor/sound-names
                (fn [] (keys @sounds))
                :editor/play-sound!
                (fn [sound-name] 
                  (play! (safe-get @sounds sound-name)))
                }
        property-k-order-index (zipmap [:property/id
                                        :property/pretty-name
                                        :entity/image
                                        :entity/animation
                                        :entity/species
                                        :creature/level
                                        :entity/width
                                        :entity/height
                                        :entity/flying?
                                        :item/slot
                                        :projectile/speed
                                        :projectile/max-range
                                        :projectile/piercing?
                                        :skill/action-time-modifier-key
                                        :skill/action-time
                                        :skill/start-action-sound
                                        :skill/cost]
                                       (range))
        property-types [:properties/audiovisuals
                        :properties/creatures 
                        :properties/items
                        :properties/projectiles
                        :properties/skills]
        property-editor-window (fn property-editor-window [property]
                                 (let [schema (get schemas (keyword "properties" (namespace (:property/id property))))
                                       widget-value (fn widget-value [[schema-k] widget]
                                                      (case schema-k
                                                        :s/animation (default-widget-value widget)
                                                        :s/boolean (boolean-widget-value widget)
                                                        :s/enum (enum-widget-value widget)
                                                        :s/image (default-widget-value widget)
                                                        :s/map (into {}
                                                                     (for [widget (filter (comp vector? user-object) (children widget))
                                                                           :let [[k _] (user-object widget)]]
                                                                       [k (widget-value (get schemas k) widget)]))
                                                        :s/number (number-widget-value widget)
                                                        :s/one-to-many (one-to-many-widget-value widget)
                                                        :s/one-to-one (one-to-one-widget-value widget)
                                                        :s/qualified-keyword (default-widget-value widget) 
                                                        :s/some (default-widget-value widget)
                                                        :s/sound (default-widget-value widget)
                                                        :s/string (string-widget-value widget)
                                                        :s/val-max (val-max-widget-value widget)))
                                       rebuild-editor-window! (fn []
                                                                (let [window (-> (get-root @editor-stage)
                                                                                 (find-actor "moon.ui.clojure.editor-window"))
                                                                      map-widget-table (find-actor window "moon.db.schema.map.ui.widget")
                                                                      property (widget-value schema map-widget-table)]
                                                                  (remove! window)
                                                                  (add-actor! @editor-stage (property-editor-window property))))
                                       create-map-widget (fn [schema m build-widget]
                                                           (map-widget-table-create
                                                             {:map-schema-keys (map-keys (malli-form schemas schema))
                                                              :rebuild-editor-window! rebuild-editor-window!
                                                              :schema schema
                                                              :widget-value widget-value
                                                              :skin @skin
                                                              :editor editor
                                                              :new-default-value-widget (fn [k]
                                                                                          (build-widget (get schemas k)
                                                                                                        k
                                                                                                        (let [schema (get schemas k)]
                                                                                                          (cond
                                                                                                            (#{:s/map} (schema 0)) {}
                                                                                                            :else nil))))
                                                              :k->widget (into {}
                                                                               (for [[k v] m]
                                                                                 [k (build-widget (get schemas k) k v)]))
                                                              :k->optional? #(optional? (malli-form schemas schema) %)
                                                              :ks-sorted (map key (sort-by (fn [[k _]] (get property-k-order-index k Integer/MAX_VALUE)) m))
                                                              :opt? (seq (set/difference (optional-keyset (malli-form schemas schema))
                                                                                         (set (keys m))))}))
                                       create-widget (fn create-widget [[schema-k :as schema] v]
                                                       (case schema-k
                                                         :s/animation (create-animation-widget 
                                                                        {:columns (for [image (:animation/frames v)]
                                                                                    (scaled-image-button (image->texture-region image) 2))
                                                                         :pad 1})
                                                         :s/boolean (create-boolean-widget v @skin)
                                                         :s/enum (create-enum-widget schema v @skin)
                                                         :s/image (create-image-widget v image->texture-region)
                                                         :s/map (create-map-widget schema v
                                                                                   (fn build-widget [schema k v] 
                                                                                     (let [widget (create-widget schema v)]
                                                                                       (set-user-object! widget [k v])
                                                                                       widget)))
                                                         :s/number (create-number-widget schema v @skin)
                                                         :s/one-to-many (create-one-to-many-widget schema v @skin editor)
                                                         :s/one-to-one (create-one-to-one-widget schema v editor)
                                                         :s/qualified-keyword (create-default-widget v @skin)
                                                         :s/some (create-default-widget v @skin)
                                                         :s/sound (create-sound-widget ((:editor/sound-names editor))
                                                                                       v 
                                                                                       (:editor/play-sound! editor)
                                                                                       @skin
                                                                                       ((:editor/get-viewport editor))
                                                                                       (:editor/add-actor! editor))
                                                         :s/string (create-string-widget schema v @skin)
                                                         :s/val-max (create-val-max-widget schema v @skin)))
                                       widget (create-widget schema property)
                                       scroll-pane-height (world-height (get-viewport @editor-stage))
                                       property-id (:property/id property)
                                       with-window-close (fn [f]
                                                           (fn [actor]
                                                             (try
                                                               (swap! db f)
                                                               (remove! (first-ascendant actor Window))
                                                               (catch Throwable t
                                                                 (binding [*print-level* 3]
                                                                   (pretty-repl/pretty-pst t 24))))))
                                       on-delete (with-window-close 
                                                   (fn [db]
                                                     (assert (contains? db property-id))
                                                     (let [new-db (dissoc db property-id)]
                                                       (save! new-db properties-file)
                                                       new-db)))
                                       on-save (with-window-close 
                                                 (fn [db]
                                                   (let [property (widget-value schema widget)
                                                         id (:property/id property)]
                                                     (assert (contains? property :property/id))
                                                     (assert (contains? db id))
                                                     (let [k (keyword "properties" (namespace (:property/id property)))]
                                                       (validate-hum (malli-schema schemas k) property))
                                                     (let [new-db (assoc db id property)]
                                                       (save! new-db properties-file)
                                                       new-db))))
                                       table (property-editor-table widget on-save on-delete @skin)
                                       window (->Window "[SKY]Property[]" @skin)]
                                   (pad! (cell-defaults window) 5)
                                   (let [c (add-cell! window (scroll-pane table @skin))]
                                     (width! c (+ (get-width table) 50))
                                     (height! c (min (- scroll-pane-height 50)
                                                     (get-height table))))
                                   (row! window)
                                   (pack! window)
                                   (add-cell! (title-table window)
                                         (doto (->TextButton "X" @skin)
                                           (add-listener! (change-listener
                                                            (fn [_event _actor]
                                                              (remove! window))))))
                                   (set-modal! window true)
                                   (add-actor! window (actor
                                                              {:act!
                                                               (fn [this _delta]
                                                                 (when (key-just-pressed? (input) keys-enter)
                                                                   (on-save this)))
                                                               :draw!
                                                               (fn [_this _batch _parent-alpha])}))
                                   (set-name! window "moon.ui.clojure.editor-window")
                                   window))
        main-window (fn []
                      (let [window (->Window "Edit" @skin)]
                        (doseq [property-type property-types]
                          (add-cell! window (doto (->TextButton (str/capitalize (name property-type)) @skin)
                                         (add-listener! (change-listener
                                                          (fn [_event _actor]
                                                            (add-actor! @editor-stage
                                                                        (property-overview-window
                                                                          property-type
                                                                          (fn [_actor id]
                                                                            (add-actor! @editor-stage
                                                                                        (property-editor-window ((:editor/get-property editor) id))))
                                                                          editor)))))))
                          (row! window))
                        (pack! window)
                        window))
        state (atom nil)]
    {:create!
     (fn []
       (let [batch (sprite-batch)]
         (reset! skin (->Skin (internal (files) (:skin editor-config))))
         (set-markup-enabled! (data (get-font @skin "default-font")) true)
         (reset! editor-stage (stage (fit-viewport 1440 900) batch))
         (reset! sounds (into {}
                              (for [path (-> (:sounds editor-config) io/resource slurp edn/read-string)]
                                [path (new-sound (audio) (internal (files) path))])))
         (reset! textures (create-textures #(internal (files) %) 
                                           (:textures editor-config)))
         (set-input-processor! (input) @editor-stage)
         (add-actor! @editor-stage (main-window))
         (reset! state {
                        :dispose! (fn []
                                    (run! dispose! (vals @sounds))
                                    (dispose! batch)
                                    (dispose! @skin)
                                    (run! dispose! (vals @textures)))
                        :render! (fn []
                                   (clear! 0 0 0 0)
                                   (act! @editor-stage)
                                   (stage-draw! @editor-stage))
                        :resize! (fn [width height]
                                   (vp-update! (get-viewport @editor-stage) width height true))
                        })))
     :dispose! (fn [] ((:dispose! @state)))
     :render! (fn [] ((:render! @state)))
     :resize!  (fn [width height] ((:resize! @state) width height))
     :pause! (fn [])
     :resume! (fn [])
     }))

(defn editor! []
  (application (merge
                     (editor-application-listener
                       {
                        :skin "skin/uiskin.json"
                        :sounds "sounds.edn"
                        :textures {:folder "resources/"
                                   :extensions #{"png" "bmp"}}
                        })
                     {:title "Editor"
                      :width 1440 
                      :height 900 
                      :fps 60})))

(defn fit-to-size! [camera tiled-map]
  (let [width (pget (get-properties tiled-map) "width")
        height (pget (get-properties tiled-map) "height")
        pos (position camera)
        px (float (/ width 2))
        py (float (/ height 2))
        x-diff (max (- px (float 0)) (- (float width) px))
        y-diff (max (- (float height) py) (- py (float 0)))
        vp-ratio-w (/ (* x-diff 2) (viewport-width camera))
        vp-ratio-h (/ (* y-diff 2) (viewport-height camera))]
    (set-x! pos px)
    (set-y! pos py)
    (set-zoom! camera (max vp-ratio-w vp-ratio-h))
    (update! camera)))

(defn generate-tiled-map [level-fn db textures]
  (let [tiled-map (:tiled-map 
                    (level-fn {:level/creature-properties
                               (prepare-creature-tiles
                                 (all-raw db :properties/creatures)
                                 #(get-texture-region textures %))
                               :textures textures}))]
    (TiledMapTileLayer/.setVisible (get-layer (get-layers tiled-map) "creatures") true)
    tiled-map))

(defn tree-node ^Tree$Node [actor]
  (proxy [Tree$Node] [actor]))

(defn levelgen-create! 
  [{:keys [db world-unit-scale width height skin textures stage-w stage-h]}]
  (let [world-width (* width world-unit-scale)
        world-height (* height world-unit-scale)
        files (files)
        input (input)
        batch (sprite-batch)
        skin (->Skin (internal files skin))
        textures (create-textures #(internal files %) textures)
        camera (doto (orthographic-camera)
                 (set-to-ortho! false world-width world-height))
        viewport (fit-viewport world-width world-height camera)
        tiled-map (atom (generate-tiled-map create-uf-caves db textures))
        stage (stage (fit-viewport stage-w stage-h) batch)]
    (add-actor! stage (let [^Window window (->Window "Tree" skin)
                            ^Tree tree (Tree. (as-skin skin))
                            pane (scroll-pane tree skin)
                            fit-window! (fn []
                                          (pack! window)
                                          (.setSize window
                                                    (float (min (.getWidth window) (- stage-w 40)))
                                                    (float (min (.getHeight window) (- stage-h 40)))))]
                        (.add tree (let [^Tree$Node node (tree-node (->Label "db" skin))]
                                     ; all properties!
                                     #_(doseq [k (keys db)]
                                       (.add node (tree-node (->Label (name k) skin))))
                                     node))
                        (.add tree (tree-node (->Label "files" skin)))
                        (.add tree (tree-node (->Label "input" skin)))
                        (.add tree (let [^Tree$Node node (tree-node (->Label "batch" skin))]
                                     (doseq [k (keys (bean batch))]
                                       (.add node (tree-node (->Label (name k) skin))))
                                     node))
                        (.add tree (tree-node (->Label "world-unit-scale" skin)))
                        (.add tree (tree-node (->Label "skin" skin)))
                        (.add tree (tree-node (->Label "textures" skin)))
                        (.add tree (tree-node (->Label "camera" skin)))
                        (.add tree (tree-node (->Label "viewport" skin)))
                        (.add tree (let [^Tree$Node node (tree-node (->Label (str "tiled-map" "-" (class @tiled-map)) skin))
                                         data (bean @tiled-map)]
                                     (println data)
                                     (doseq [[k v] data]
                                       (.add node (tree-node (->Label (str (name k) " - " (class v)) skin))))
                                     node))
                        (.add tree (tree-node (->Label "stage" skin)))
                        (add-listener! tree
                                           (proxy [ClickListener] []
                                             (clicked [_event _x _y]
                                               (fit-window!))))
                        (doto (add-cell! window pane)
                          (expand!)
                          (fill-x!)
                          (fill-y!))
                        (.setResizable window true)
                        (fit-window!)
                        (set-position! window 40 40)
                        window))
    (add-actor! stage (let [window (->Window "Edit" skin)] 
                        (doseq [[label level-fn] [["Vampire" create-vampire-level]
                                                  ["UF Caves" create-uf-caves]
                                                  ["Modules" create-modules-level]]]
                          (add-cell! window (doto (->TextButton (str "Generate " label) skin)
                                              (add-listener! (change-listener
                                                                   (fn [_event _actor]
                                                                     ; oooh! an UI event is a full application event
                                                                     ; so we should pass it to UI sys
                                                                     (dispose! @tiled-map)
                                                                     (reset! tiled-map (generate-tiled-map level-fn db textures))
                                                                     (fit-to-size! camera @tiled-map))))))
                          (row! window))
                        (pack! window)
                        window))
    (set-input-processor! input stage)
    (fit-to-size! camera @tiled-map)
    {:dispose! (fn []
                 (dispose! batch)
                 (dispose! skin)
                 (run! dispose! (vals textures))
                 (dispose! @tiled-map))
     :render! (fn []
                (clear! 0 0 0 0) 
                (set-projection-matrix! batch (combined camera))
                (begin batch)
                (draw-tiled-map! @tiled-map
                                 batch
                                 (camera-view-bounds camera)
                                 (constantly white)
                                 world-unit-scale)
                (end batch)
                (doseq [[k f] {keys-minus (fn [camera]
                                            (set-zoom! camera (max 0.1 (+ (zoom camera) 0.1)))
                                            (update! camera))
                               keys-equals (fn [camera]
                                             (set-zoom! camera (max 0.1 (+ (zoom camera) -0.1)))
                                             (update! camera))
                               keys-left (fn [camera]
                                           (let [pos (position camera)]
                                             (set-x! pos (- (vec3-x pos) 1))
                                             (update! camera)))
                               keys-right (fn [camera]
                                            (let [pos (position camera)]
                                              (set-x! pos (+ (vec3-x pos) 1))
                                              (update! camera)))
                               keys-up (fn [camera]
                                         (let [pos (position camera)]
                                           (set-y! pos (+ (vec3-y pos) 1))
                                           (update! camera)))
                               keys-down (fn [camera]
                                           (let [pos (position camera)]
                                             (set-y! pos (- (vec3-y pos) 1))
                                             (update! camera)))}]
                  (when (key-pressed? input k)
                    (f camera)))
                (act! stage)
                (stage-draw! stage))
     :resize! (fn [width height]
                (vp-update! (get-viewport stage) width height true)
                (vp-update! viewport width height false))}))

(defn levelgen-application-config []
  (let [state (atom nil)]
    {:create! (fn []
                (reset! state (levelgen-create!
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
     :dispose! (fn []
                 ((:dispose! @state))) 
     :render! (fn []
                ((:render! @state))) 
     :resize! (fn [width height]
                ((:resize! @state) width height))
     :pause! (fn [])
     :resume! (fn [])
     :title "Levelgen"
     :width 1440
     :height 900
     :fps 60}))

(defn levelgen! []
  (application 
    (levelgen-application-config)))

(comment
  ; smoke test
  ; draw text
  ; levelgen
  ; game
  ; editor 
  )
