// Wait for DOM to be fully loaded
document.addEventListener('DOMContentLoaded', function() {

    // Colors from palette
    const colors = {
        blackPearl: '#0D0D0D',
        luxuryGold: '#C5A253',
        luxuryGoldTransparent: 'rgba(197, 162, 83, 0.2)',
        ivory: '#FAF7F2',
        deepGreen: '#1E5631',
        burgundy: '#7A1E1E',
        darkSlate: '#2B2F38',
        softGray: '#F2F2F2'
    };

    // Revenue Chart (Line)
    const revenueCanvas = document.getElementById('revenueChart');
    if (revenueCanvas) {
        const ctxRevenue = revenueCanvas.getContext('2d');

        // Create Gradient
        const gradientRevenue = ctxRevenue.createLinearGradient(0, 0, 0, 400);
        gradientRevenue.addColorStop(0, colors.luxuryGoldTransparent);
        gradientRevenue.addColorStop(1, 'rgba(197, 162, 83, 0)');

        new Chart(ctxRevenue, {
            type: 'line',
            data: {
                labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug'],
                datasets: [{
                    label: 'Revenue ($)',
                    data: [1200000, 1900000, 1700000, 2400000, 2200000, 3100000, 3500000, 4293000],
                    borderColor: colors.luxuryGold,
                    backgroundColor: gradientRevenue,
                    borderWidth: 2,
                    pointBackgroundColor: colors.blackPearl,
                    pointBorderColor: colors.luxuryGold,
                    pointRadius: 4,
                    pointHoverRadius: 6,
                    fill: true,
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: {
                        backgroundColor: colors.blackPearl,
                        titleColor: colors.luxuryGold,
                        bodyColor: colors.ivory,
                        borderColor: colors.luxuryGold,
                        borderWidth: 1,
                        padding: 10,
                        displayColors: false,
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        grid: { color: 'rgba(0,0,0,0.05)' },
                        ticks: { color: colors.darkSlate, font: { family: 'Inter' } }
                    },
                    x: {
                        grid: { display: false },
                        ticks: { color: colors.darkSlate, font: { family: 'Inter' } }
                    }
                }
            }
        });
    }

    // Category Chart (Doughnut)
    const categoryCanvas = document.getElementById('categoryChart');
    if (categoryCanvas) {
        const ctxCategory = categoryCanvas.getContext('2d');
        new Chart(ctxCategory, {
            type: 'doughnut',
            data: {
                labels: ['Watches', 'Cars', 'Art', 'Jewelry', 'Others'],
                datasets: [{
                    data: [30, 25, 20, 15, 10],
                    backgroundColor: [
                        colors.blackPearl,
                        colors.luxuryGold,
                        colors.darkSlate,
                        colors.deepGreen,
                        '#E5E5E5'
                    ],
                    borderWidth: 0,
                    hoverOffset: 4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: {
                            usePointStyle: true,
                            pointStyle: 'circle',
                            padding: 20,
                            font: { family: 'Inter', size: 12 }
                        }
                    }
                },
                cutout: '75%'
            }
        });
    }

    // Profile dropdown
    const profileBtn = document.getElementById("profile-btn");
    const profileMenu = document.getElementById("profile-menu");

    if (profileBtn && profileMenu) {
        profileBtn.addEventListener("click", () => {
            profileMenu.style.display =
                profileMenu.style.display === "block" ? "none" : "block";
        });

        // Close dropdown when clicking outside
        document.addEventListener("click", (e) => {
            if (!profileBtn.contains(e.target) && !profileMenu.contains(e.target)) {
                profileMenu.style.display = "none";
            }
        });
    }
});