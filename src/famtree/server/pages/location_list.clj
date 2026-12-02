(ns famtree.server.pages.location-list
  (:require [hiccup.core :as h]
            [famtree.places :as places]
            [famtree.geolocate :as geolocate]
            [famtree.server.pages.common :as common]
            [famtree.server.location :as location]
            [famtree.server.mapping-js :as mapping-js]
            [famtree.server.record-views :as rec-views]
            [famtree.server.breadcrumbs :as breadcrumbs]))

;; Pages which show multiple locations

(defn locations-page
  "List locations - `show-all` shows all, even those with lat/long already set
  if show-all is not true, then only those with no lat-long set are shown"
  [show-all?]
  (let [all-locs (places/unique-locations)]
    (h/html
     [:head [:title "Locations"]
      (common/oat-header)]
     [:body 
      (breadcrumbs/with-home "Locations")
      [:div {:class "card"}
       [:p (str (count all-locs)
                " locations ("
                (count (location/locations-without-geo))
                " with no location set)")]
       [:ul
        (for [loc all-locs
              :when (or show-all?
                        (not (geolocate/has-geoloc? loc)))]
          (let [loc-hash (hash loc)]
            [:li
             [:a {:href (str "/location/" loc-hash)} loc]]))]]])))

(defn location-for-year
  "Show all location with activity for a given year"
  [year-str]
  (let [year (Integer/parseInt year-str)
        {all-recs-for-year :recs
         all-locs-for-year :locs} (location/locations-for-year year)]
    (h/html
      [:head [:title "Locations for " (str year)]
       (common/oat-header)
       (mapping-js/headers-default)]
      [:body 
       (breadcrumbs/with-home (str "Locations for " year))
       [:p {:style "font-size: var(--text-7))"}
        [:a {:href (str "/locations-by-year/" (dec year))}
         "Prev (" (str (dec year) ")")]
        " | "
        [:a {:href (str "/locations-by-year/" (inc year))}
         "Next (" (str (inc year)) ")"]]
       [:div {:id "map" :class "card"}]
       [:script {:src "/gen-static/mapping-main.js"}]
       [:script {:src "/gen-static/map-default.js"}]
       (mapping-js/script-add-map-pins all-locs-for-year)
       [:p "Does not show census records; only birth/deaths/marriages"]
       [:div {:class "card"}
        [:h2 "Records for " (str year)]
        (for [each-rec all-recs-for-year]
          (rec-views/basic-row-with-link each-rec))]])))

