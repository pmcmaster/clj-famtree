(ns famtree.server.pages.link-records
  (:require [hiccup.core :as h]
            [famtree.server.pages.common :as common]
            [famtree.server.pages.record :as record-page]
            ))

(defn set-link-page
  "Page to set up links between one record and another record type"
  [rec-hash-str other-rec-hash-str]
  (h/html
    [:head [:title "Linking record with " other-rec-hash-str]
     (common/oat-header)]
    [:body
     (record-page/record-card rec-hash-str)
     (record-page/record-card other-rec-hash-str)
     [:br {:style "clear: both"}]
     [:form {:action "/set-link" :method "post"}
      [:input {:name "rec1-hash" :type "hidden" :value rec-hash-str}]
      [:input {:name "rec2-hash" :type "hidden" :value other-rec-hash-str}]
      [:button {:action "submit"} "Link these records"]]]))

