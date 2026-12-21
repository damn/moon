(comment
      (def ppp tiled-map)
      (bean (deref ppp))
      {:class ;com.badlogic.gdx.maps.tiled.TiledMap, 
       :layers ;#object[com.badlogic.gdx.maps.MapLayers 0x1601d82f "com.badlogic.gdx.maps.MapLayers@1601d82f"], 
       :properties ;j#object[com.badlogic.gdx.maps.MapProperties 0x1519692f "MapProperties{properties={width=87, tilewidth=48, height=72, tileheight=48}}"], 
       :tileSets ;#object[com.badlogic.gdx.maps.tiled.TiledMapTileSets 0x128b0252 "com.badlogic.gdx.maps.tiled.TiledMapTileSets@128b0252"]}


      (:layers (bean @ppp))
      ;#object[com.badlogic.gdx.maps.MapLayers 0x1601d82f "com.badlogic.gdx.maps.MapLayers@1601d82f"]
      ; TODO show layers/properties/etc. 
      ; show the data in the editor
      
      )
