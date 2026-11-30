(ns famtree.server.record-views
  (:require [famtree.records]
            [hiccup.core :as h]
            [clojure.string :as str])
  (:import [famtree.records
            BirthRec DeathRec MarriageRec CensusRec]))

;; Basic display of records in HTML in some semi-helpful (though not pretty) way

(defprotocol HTMLDisplay
  "functions for printing records in html"
  (basic-row [this] "basic record details in a row of text")
  (rec-label [this] "short label for this record type")
  (unique-fields [this] "fields specific for this record type"))

(def basic-sep
  "record separator for basic display"
  " | ")

(defn field-p-from-rec
  "Paragraph element, displaying the info for `field` from `rec`"
  [field rec]
  (h/html [:p (str field) ": " (str (field rec))]))

(def common-fields
  "fields which all records have"
  [:year :forename :surname :rd-name :rec-ref])

(defn field-detail-card
  "field detail for a record"
  [rec]
  (h/html [:div {:class "card"
          :style "float: left"}
    (for [field (concat common-fields (unique-fields rec))]
      (field-p-from-rec field rec))]))

(defn breadcrumb
  "Breadcrumb info for `rec` of type `rec-type`"
  [rec rec-type]
  (h/html
    [:nav {:aria-label "Breadcrumb"}
     [:ol {:class "unstyled hstack"
           :style "font-size: var(--text-7)"}
      [:li
       [:a {:href "/" :class "unstyled"} "Home"]]
      [:li {:aria-hidden "true"} "/"]
      [:li
       [:a {:href "/locations" :class "unstyled"}
        rec-type " record for " (:surname rec) ", " (:forename rec)]]]]))

(defn field-detail-page
  "page with detail on a record and its fields"
  [rec rec-type]
  (h/html
    (breadcrumb rec rec-type)
    (field-detail-card rec)))

(defn detail-page
  "Detail page for a record"
  [rec]
  (field-detail-page rec (rec-label rec)))

;; Scope to remove duplication here. Leaving as-is for now while some of the
;; output is adjusted often for records
(extend-protocol HTMLDisplay
  DeathRec
  (basic-row [this] (str/join basic-sep ["D" (:year this)
                                         (:forename this) (:surname this)
                                         (:gender this)
                                         (:mm-name this)
                                         (:age-at-death this)
                                         (:rd-name this)]))
  (rec-label [_this] "Death")
  (unique-fields [_this] [:gender :mm-name :age-at-death])

  BirthRec
  (basic-row [this] (str/join basic-sep ["B" (:year this)
                                         (:forename this) (:surname this)
                                         (:gender this)
                                         (:mm-name this)
                                         (:rd-name this)]))
  (rec-label [_this] "Birth")
  (unique-fields [_this] [:gender :mm-name])
  
  CensusRec
  (basic-row [this] (str/join basic-sep ["C" (:year this)
                                         (:forename this) (:surname this)]))
  (rec-label [_this] "Census")
  (unique-fields [_this] [:gender :county-city :age-at-census])

  MarriageRec
  (basic-row [this] (str/join basic-sep ["M" (:year this)
                                         (:forename this) (:surname this)
                                         (:spouse-forename this)
                                         (:spouse-surname this)
                                         (:rd-name this)]))
  (rec-label [_this] "Marriage")
  (unique-fields [_this] [:spouse-forename :spouse-surname]))

(defn basic-row-with-link
  "Basic info for a row with a link to detail for the record"
  [record]
    [:p (basic-row record)
    " "
    [:a {:href (str "/record/" (hash record))} "Details"]])

