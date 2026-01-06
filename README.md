# Ignite : Fueling Impact Through Action

An ML-powered Android application that connects volunteers with meaningful opportunities through personalised recommendations.

## Overview

Ignite is a volunteer matching platform designed to bridge the gap between individuals wanting to make a difference and organisations seeking volunteers. The app uses machine learning to provides personalised opportunity recommendations based on skills, interests, availability, and causes.

## Features

### For Volunteers
- **Personalised Recommendations**: ML-powered matching based on your skills, interests, and availability
- **Browse & Search**: Explore opportunities with advanced filtering options
- **Request & Apply**: Submit applications for opportunities that interest you
- **Integrated Messaging**: Communicate directly with organisation representatives
- **Track Progress**: View your volunteer history, hours, and impact through a personal dashboard
- **Rate Experiences**: Provide feedback on completed volunteering opportunities

### For Organisations
- **Post Opportunities**: Create and manage volunteering opportunities
- **Review Applications**: Accept or decline volunteer requests
- **Communicate**: Chat with volunteers through integrated messaging
- **Analytics Dashboard**: Track volunteer participation and ratings


## Machine Learning Approach

The recommendation system uses a hybrid filtering approach combining:
- **Collaborative Filtering**: Matrix factorization to learn from user-opportunity interactions
- **Content-Based Filtering**: TF-IDF skill weighting, binary cause matching, and commitment scoring
- **LightFM Model**: Optimised with WARP loss for ranking-based recommendations

This hybrid approach delivers interpretable and relevant opportunity matches that consider both user preferences and domain-specific features.

---

Built with ❤️ to make volunteering more accessible and impactful.
