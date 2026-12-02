(ns famtree.server.breadcrumbs
  (:require [hiccup.core :as h]))

(defn breadcrumb-home-link
  "Element in breadcrumbs that links to the home page"
  []
  [:li [:a {:href "/" :class "unstyled"} "Home"]])

(defn with-home
  "Breadcrumb nav display. `crumbs` is a list of pairs of elements, link-text
  and link-href. `crumbs` is effectively optional.
  `final-text` is the final crumb in the trail, rendered bold without any
  link target. This is typically the current page"
  ([crumbs final-text]
   (h/html
     [:nav {:aria-label "Breadcrumb"}
      [:ol {:class "unstyled hstack"
            :style "font-size: var(--text-7)"}
       (breadcrumb-home-link)
       (for [[link-text link-href] crumbs]
         (h/html [:li {:aria-hidden "true"} "/"]
                 [:li [:a {:href link-href :class "unstyled"}
                       link-text]]))
       (h/html [:li {:aria-hidden "true"} "/"]
               [:li [:strong final-text]])]]))
  ([final-text]
   (with-home [] final-text)))


