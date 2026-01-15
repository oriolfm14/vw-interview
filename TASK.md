# Interview Task Description

User consents

Welcome to the VW DIGITAL:HUB backend technicaltest!

Technical Aspects to Keep in Mind

• Implementing Hexagonal Architecture and tactical patterns from Domain-Driven
Design (DDD) will be highly valued. While it is not mandatory to use these
approaches, our projects utilize these patterns and architectures, so incorporating
them would be greatly beneficial. But only use DDD, if you really know what you are
doing! Stick to things you know, explain them well, tell us things you are not used to,
that is what we are looking for in this challenge.
• In our daily work we use Kotlin, Spring boot and much more. Therefore, this
challenge should be done using Java or Kotlin, with Spring boot if possible. If you are
not familiar with these languages, Python would be fine as well.
• Clean code is a must, and even if you are alone - show us how you are using git
correctly (commit messages etc.). And please add a nice readme file, that explains
the reviewer how to start and use your code. Feel free to add many explanations or
assumptions to the readme file as well!
• You can use AI, if you know how to use it and what it is doing. In the next interview
round, we will ask you questions for specific details in your code and why you did it
this way!
• As programmers, we love to sleep soundly at night. Therefore, it would be ideal if
you ensure your code works correctly. Feel free to use any testing approach that
suits your project best, such as unit tests or integration tests. Remember, a well-
tested code is a reliable code, providing peace of mind for both you and your team.

The challenge
• You're building a Preference Center for your users where they can manage their
choice regarding the channel they want to get notified on.
You're building a Preference Center for your users

    ◦ They can choose between getting notified by email , SMS, neither, or both. To
    do this you need to provide an API to manage your users and their consents.


• A user will be identified by an email and can have multiple consent change events
that modify the user consent status.

• Each choice made by a user generates a consent change event. A consent change
event belongs to one user.

• For audit purposes, it is expected to always have a full history of the events that
led to the user's current consent status, as the user can make changes to their
consent at any point in time.

    ◦ This history management has to be handled by another process asynchronously.
    This means that our application is the producer and another application B is the
    consumer (it is not mandatory to build the consumer. It is up to you)

• The goal of this challenge is to build the simplest possible consent and user storage
API.

Product specification

The API you are building supports CRUD operations on user and event entities with
the following rules:


• A user can have multiple events that, when applied in the order of
their creation, will generate the current user consent status.
• A user accepts only one required field (email) that must be a valid email address
and unique. If any of the requirements are not satisfied, the API must return a 422
response.
• Consent IDs can be one of the following: email_notifications or sms_notifications
• Consent change events can only be read and created, not update or deleted.
• A consent change event belongs to a single user.

Examples

After creating a user, the request will return:

{ "id": "00000000-0000-0000-0000-000000000000", "email": "valid@email.com",
"consents": [] }

If two events are created in this order:

{ "user": { "id": "00000000-0000-0000-0000-000000000000" }, "consents": [ {
"id": "email_notifications", "enabled": true } ] }

{ "user": { "id": "00000000-0000-0000-0000-000000000000" }, "consents": [ {
"id": "email_notifications", "enabled": false }, { "id": "sms_notifications",
"enabled": true } ] }

The resulting user will be:

{ "id": "00000000-0000-0000-0000-000000000000", "email": "valid@email.com",
"consents": [ { "id": "email_notifications", "enabled": false }, { "id":
"sms_notifications", "enabled": true } ] }

Submitting the technical challenge
• We recognize that time is our most precious asset, which is why we have devised a
technical assessment that should be fairly short and will allow us to identify your
technical capabilities. Don’t spend more than 20 hours on it!
◦ If you can not end the test completely, do not worry! Just explain the reason and
explain with your own words how you will develop the pending parts.
• We ask that you submit the challenge through GitHub or by email (sending the code
as a zip). Kindly add the specified GitHub user ( https://github.com/lennart-vw ) as a
collaborator to your repository.
• Please add your name to the readme file.

