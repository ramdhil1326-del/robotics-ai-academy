# RoboTech Academy – Robotics Classes

A static website for teaching robotics to students. Built with HTML, CSS, and JavaScript. No backend required – data is stored in the visitor's browser (localStorage).

## Pages

- **Home** – Overview and course levels
- **Courses & Fees** – Three levels: Basic, Intermediate, Advanced Robotics
- **Demo Videos** – YouTube video embeds
- **Register** – Student registration and enrollment
- **My Account** – Login, dashboard, enrollment status
- **Exam & Certificate** – Final exam, instant certificate on pass
- **R&D Lab** – Research projects
- **Internship** – Eligibility and internship certificate

## Getting Started

Just open `index.html` in any browser. No build step needed.

## Customization

Edit the `CONFIG` section at the top of `script.js`:

- `ACADEMY.name` – Academy name
- `ACADEMY.currency` – Currency code
- `ACADEMY.passMark` – Exam pass mark (default 70)
- `ACADEMY.contact` – Contact email
- `COURSES` – Course details, fees, modules, exam questions
- `VIDEOS` – YouTube video IDs

## Hosting (Free)

- **GitHub Pages** – Settings → Pages → Deploy from branch → master → / (root)
- **Netlify Drop** – Drag the folder onto app.netlify.com/drop
- **Vercel** – Import the repo

## Notes

- Accounts and enrollments are stored in localStorage (per browser/device). For cross-device support, a backend is needed.
- Payment is demo mode only (no real payment integration).
- Passwords are stored in plain text in localStorage – not suitable for production use without a real backend.

## License

MIT