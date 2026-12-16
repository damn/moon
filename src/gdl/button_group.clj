(ns gdl.button-group)

(defprotocol ButtonGroup
  (add! [button-group button])
  (remove! [button-group button])
  (checked [button-group]))

